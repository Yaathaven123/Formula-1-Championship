import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

public class Race  implements Serializable {
    private static final long serialVersionUID = -2340040149726196430L;

    private Date date;
    private ArrayList<Formula1Driver> racers = new ArrayList<>();

    public Race(Date date, ArrayList<Formula1Driver> racers){
        this.date = date;
        this.racers = new ArrayList<>();
        for (Formula1Driver d : racers) {
            this.racers.add(new Formula1Driver(d.getDriverName(), d.getDriverLocation(),
                d.getDriverTeam(), d.getNoOfRaces(), d.getAllPositions()));
        }

    }


    public void setDate(Date date){
        this.date = date;
    }

    public void setPositions(ArrayList<Formula1Driver> racers){
        this.racers = new ArrayList<>();
        for (Formula1Driver d : racers) {
            this.racers.add(new Formula1Driver(d.getDriverName(), d.getDriverLocation(),
                d.getDriverTeam(), d.getNoOfRaces(), d.getAllPositions()));
        }
    }

    public Date getDate() {
        return date;
    }

    public ArrayList<Formula1Driver> getRacers(){
        return racers;
    }

    public String toString(){
        return "date" + date
                + "racers" + racers;
    }

}
