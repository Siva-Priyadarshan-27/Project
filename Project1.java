import java.util.*;

// ---------------- Command Pattern -----------------
interface Command {
    void execute();
}

class MoveCommand implements Command {
    private Rover rover;
    public MoveCommand(Rover rover) { this.rover = rover; }
    public void execute() { rover.move(); }
}

class LeftCommand implements Command {
    private Rover rover;
    public LeftCommand(Rover rover) { this.rover = rover; }
    public void execute() { rover.turnLeft(); }
}

class RightCommand implements Command {
    private Rover rover;
    public RightCommand(Rover rover) { this.rover = rover; }
    public void execute() { rover.turnRight(); }
}

// ---------------- Direction Strategy -----------------
interface Direction {
    void move(Rover rover);
    Direction turnLeft();
    Direction turnRight();
    String getName();
}

class North implements Direction {
    public void move(Rover rover) { rover.setY(rover.getY() + 1); }
    public Direction turnLeft() { return new West(); }
    public Direction turnRight() { return new East(); }
    public String getName() { return "N"; }
}
class South implements Direction {
    public void move(Rover rover) { rover.setY(rover.getY() - 1); }
    public Direction turnLeft() { return new East(); }
    public Direction turnRight() { return new West(); }
    public String getName() { return "S"; }
}
class East implements Direction {
    public void move(Rover rover) { rover.setX(rover.getX() + 1); }
    public Direction turnLeft() { return new North(); }
    public Direction turnRight() { return new South(); }
    public String getName() { return "E"; }
}
class West implements Direction {
    public void move(Rover rover) { rover.setX(rover.getX() - 1); }
    public Direction turnLeft() { return new South(); }
    public Direction turnRight() { return new North(); }
    public String getName() { return "W"; }
}

// ---------------- Composite: Grid + Obstacles ---------------

interface GridComponent {
    boolean hasObstacleAt(int x, int y);
}

class Obstacle implements GridComponent {
    private int x, y;
    public Obstacle(int x, int y) { this.x = x; this.y = y; }
    public boolean hasObstacleAt(int x, int y) {
        return this.x == x && this.y == y;
    }
}

class Grid implements GridComponent {
    private int width, height;
    private List<GridComponent> children = new ArrayList<>();
    public Grid(int width, int height) { this.width = width; this.height = height; }

    public void add(GridComponent comp) { children.add(comp); }

    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public boolean hasObstacleAt(int x, int y) {
        for (GridComponent c : children) {
            if (c.hasObstacleAt(x, y)) return true;
        }
        return false;
    }
}

// ---------------- Rover -----------------
class Rover {
    private int x, y;
    private Direction direction;
    private Grid grid;
    private boolean obstacleDetected = false;

    public Rover(int x, int y, Direction direction, Grid grid) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.grid = grid;
    }

    public void move() {
        int newX = x;
        int newY = y;
        // simulate movement
        if (direction instanceof North) newY++;
        else if (direction instanceof South) newY--;
        else if (direction instanceof East) newX++;
        else if (direction instanceof West) newX--;

        if (!grid.isWithinBounds(newX, newY)) {
            System.out.println("Cannot move. Out of bounds!");
            return;
        }
        if (grid.hasObstacleAt(newX, newY)) {
            System.out.println("Obstacle detected at (" + newX + ", " + newY + "). Rover stopped.");
            obstacleDetected = true;
            return;
        }
        x = newX; y = newY;
    }

    public void turnLeft() { direction = direction.turnLeft(); }
    public void turnRight() { direction = direction.turnRight(); }

    public String reportStatus() {
        return "Rover is at (" + x + ", " + y + ") facing " + directionName() 
             + (obstacleDetected ? ". Obstacle detected." : ". No Obstacles detected.");
    }

    private String directionName() {
        if (direction instanceof North) return "North";
        if (direction instanceof South) return "South";
        if (direction instanceof East)  return "East";
        return "West";
    }

    // Getters & Setters
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public Direction getDirection() { return direction; }
}

// ----------------- Main -----------------
public class MarsRoverSimulation {
    public static void main(String[] args) {
        // Grid 10x10
        Grid grid = new Grid(10, 10);
        grid.add(new Obstacle(2, 2));
        grid.add(new Obstacle(3, 5));

        // Starting at (0,0) facing North
        Rover rover = new Rover(0, 0, new North(), grid);

        // Commands: ["M","M","R","M","L","M"]
        List<Command> commands = Arrays.asList(
            new MoveCommand(rover),
            new MoveCommand(rover),
            new RightCommand(rover),
            new MoveCommand(rover),
            new LeftCommand(rover),
            new MoveCommand(rover)
        );

        for (Command cmd : commands) {
            cmd.execute();
        }

        System.out.println("Final Position: (" + rover.getX() + ", " + rover.getY() + ", " + rover.getDirection().getName() + ")");
        System.out.println(rover.reportStatus());
    }
}