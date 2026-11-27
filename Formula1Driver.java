public class Formula1Driver  extends  Driver   {
    private static final long serialVersionUID = -8796889385362412497L;
     private int[] positions = new int[10]; // number of times 1st,2nd and 3rd
     private int points;
     private int noOfRaces;
     private final  static int[] pointScheme = {25,18,15,12,10,8,6,4,2,1};


    public Formula1Driver(String driverName, String driverLocation, String driverTeam,int noOfRaces,int[] positions) {
        super(driverName, driverLocation, driverTeam);
        this.noOfRaces = noOfRaces;
        this.positions = positions.clone();
        calculatePoints();
    }


    //setter
     public void addPositions(int pos){
         if (pos >= 0 && pos < positions.length) this.positions[pos] += 1;
     }
     public void setPoints(int points)
     {
         this.points = points;
     }
     public void setNoOfRaces(int noOfRaces){
         this.noOfRaces = noOfRaces;
     }



    //getter
    public int getPositions(int index){
        return positions[index];
    }

    public int[] getAllPositions(){
        return positions;
    }

    public int getPoints(){
        return  points;
    }
    public int getNoOfRaces() {
        return noOfRaces;
    }




    public int calculatePoints() {
        points = 0; //set points 0 so it starts a new clean calculation
        for (int i = 0; i < positions.length; i++) {
            points = positions[i] * pointScheme[i] + points;
        }
        return points;
    }

    public String toString(){
        return super.toString() +
                "positions=" + java.util.Arrays.toString(positions) +
                "points=" + points +
                "no. of races=" + noOfRaces;

    }


}
