package board;

//owner: Role 1 (map and movement)
//a square on the battlefield, row 0-7 and col 0-7
public class Position{

    //fields
    private final int row;
    private final int col;

    //constructor
    public Position(int row, int col){
        this.row = row;
        this.col = col;
    }

    //steps between two squares, no diagonals (|dr| + |dc|)
    public int distanceTo(Position other){
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    //true when both squares are on the same row or the same column
    public boolean isInLineWith(Position other){
        return row == other.row || col == other.col;
    }

    //two positions are equal when row and col match, so BFS can use them as HashMap keys
    @Override
    public boolean equals(Object o){
        if(this == o){
            return true;
        }
        if(!(o instanceof Position)){
            return false;
        }
        Position other = (Position) o;
        return row == other.row && col == other.col;
    }

    //equal positions need the same hash, or the HashMap can't find them
    @Override
    public int hashCode(){
        return row * 31 + col;
    }

    @Override
    public String toString(){
        return "(" + row + "," + col + ")";
    }

    //getters
    public int getRow(){
        return row;
    }

    public int getCol(){
        return col;
    }
}
