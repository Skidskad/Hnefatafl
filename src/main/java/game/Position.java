package game;

/**
 each object of this class represents a certain position ( row , column )
 on the playBoard
 */
public class Position implements Cloneable {
    private int row,col;

    /**
     * constructor method
     * @param row - row of the position
     * @param col - column of the position
     */
    public Position(int row,int col)
    {
        this.row=row;
        this.col=col;
    }

    /**
     * hashcode method for using this object as a key in a HashMap data structure
     * @return - array index for a new entry in a HashMap with a game.Position object as the key
     */
    @Override

    public int hashCode() {
        return 31 * Integer.hashCode(row) + Integer.hashCode(col);
    }

    /**
     * equals method for using this object as a key in a HashMap data structure
     * @param o - another position object
     * @return - true if the two positions objects represent the same position on the board
     */
    @Override
    public boolean equals(Object o)
    {
        Position pos;
        if(this==o)
            return true;
        if(o==null)
            return false;
        if(this.getClass()==o.getClass())
        {
            pos=(Position)o;
            return (this.row==pos.row && this.col==pos.col);
        }
        return false;
    }

    /**
     * implementation of the clone method of the cloneable interface
       for making this object cloneable
     * @return - a new position object with the same row and column as 'this'
     */
    @Override
    public Position clone() {
        try {
            return (Position) super.clone();
        } catch (CloneNotSupportedException e) {
            // This should never happen position class's properties are integers
            throw new AssertionError(e);
        }
    }

    /**
     * method for calculating the distance between two Positions
     * @param pos1 - game.Position object
     * @param pos2 - other game.Position object
     * @return - the distance between them
     */
    public static double calculateDistance(Position pos1,Position pos2)
    {
        return Math.sqrt(Math.pow(pos1.col - pos2.col, 2) + Math.pow(pos1.row - pos2.row, 2));
    }

    //region setters and getters
    public int getRow()
    {
        return this.row;
    }

    public int getCol()
    {
        return this.col;
    }

    public void setRow(int row)
    {
        this.row=row;
    }

    public void setCol(int col)
    {
        this.col=col;
    }
    //endregion
}

