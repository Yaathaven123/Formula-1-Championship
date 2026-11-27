import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class Formula1ChampionshipManager implements ChampionshipManager   {


    protected static ArrayList<Formula1Driver> formula1drivers = new ArrayList<Formula1Driver>();
    protected static ArrayList<Race> races = new ArrayList<>();
    protected static ArrayList<Formula1Driver> pointsSort = new ArrayList<>();  // stores drivers ordered by points




    protected static final Scanner s = new Scanner(System.in);
    private String input;



    @Override
    public void displayMenu() {

        System.out.println("\n-Select an option-\n");
        System.out.println("1.Enter new driver");
        System.out.println("2.Remove existing driver");
        System.out.println("3.Change driver in team");
        System.out.println("4.View statistics");
        System.out.println("5.View F1 table");
        System.out.println("6.Add a completed race");
        System.out.println("7.Save data to file");
        System.out.println("8.Graphical User Interface");
        System.out.println("9.Exit Program");

    }

    @Override
    public void addnewDriver(){                                                              //Create a new driver
        System.out.println("Input driver's name");
        String name  = s.nextLine().trim();
        System.out.println("Input driver's location");
        String location = s.nextLine().trim();
        System.out.println("Input driver's team");
        String team = s.nextLine().trim();
        if (name.isEmpty() || location.isEmpty() || team.isEmpty()) {
            System.out.println("Driver details cannot be blank");
            return;
        }
        for (Formula1Driver existing : formula1drivers) {
            if (existing.getDriverName().equalsIgnoreCase(name) || existing.getDriverTeam().equalsIgnoreCase(team)) {
                System.out.println("Driver name or team already exists");
                return;
            }
        }
        int positions[] = new int[10];
        int races =0;
        while(true){
            System.out.println("Choose position from 1 - 10");
            int position = readInt();
            if (position < 1 || position > 10) {
                System.out.println("Position must be between 1 and 10");
                continue;
            }
            System.out.println("Enter the number of times position " + position + " was obtained.");
            int times = readInt();
            if (times < 0) {
                System.out.println("Number of finishes must be a non-negative integer");
                continue;
            }
            positions[position -1] = times;
            System.out.println("Do you wish to continue yes/no");
            input = s.nextLine().trim();
            if(input.equalsIgnoreCase("no") || input.equalsIgnoreCase("n")){
                break;
            }else if(input.equalsIgnoreCase("yes") || input.equalsIgnoreCase("y")){
                continue;
            }
        }
        for(int i=0;i<positions.length;i++){
            races = races + positions[i];
        }
        //verifying section
        System.out.println("Name: " + name);
        System.out.println("Location: " + location);
        System.out.println("Team: " + team);

        System.out.println("Add driver to championship (yes/no)");
        input = s.nextLine().trim();
        if(input.equalsIgnoreCase("yes") || input.equalsIgnoreCase("y")){
            Formula1Driver driverAdded = new Formula1Driver(name,location,team,races,positions);
            formula1drivers.add(driverAdded); // add driver to list
            sortDrivers();  // sorting driver after updating list

        }else{
            System.out.println("No driver added");

        }


    }

    private int readInt() {
        try { return Integer.parseInt(s.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    protected static Date parseRaceDate(String value) throws ParseException {
        if (value == null || !value.matches("\\d{2}-\\d{2}-\\d{4}"))
            throw new ParseException("Expected MM-dd-yyyy", 0);
        SimpleDateFormat format = new SimpleDateFormat("MM-dd-yyyy");
        format.setLenient(false);
        return format.parse(value);
    }

    protected void recordRace(Date date, ArrayList<Formula1Driver> finishers) {
        if (finishers.isEmpty()) return;
        for (int i = 0; i < finishers.size(); i++) {
            Formula1Driver driver = finishers.get(i);
            driver.setNoOfRaces(driver.getNoOfRaces() + 1);
            driver.addPositions(i);
            driver.calculatePoints();
        }
        races.add(new Race(date, finishers));
        sortDrivers();
    }

    @Override
    public void removeDriver() {                                                       //Delete a driver and the team that the driver belongs to from the Formula 1 championship.
        System.out.println("Select driver to delete");
        printDriverList();
        String delete = s.nextLine().trim();
        for(Formula1Driver f1 : formula1drivers){
            if (f1.getDriverName().toLowerCase().equals(delete.toLowerCase())){
                    System.out.println("Do you wish to delete: "  + f1.getDriverName());
                    System.out.println("Enter yes/no");
                    String option = s.nextLine().trim();

                    if(option.equalsIgnoreCase("yes") || option.equalsIgnoreCase("y")){
                        formula1drivers.remove(f1);
                        System.out.println("------------------------------------------------------------------------------");
                        System.out.println(f1.getDriverName() + " was successfully deleted");
                        sortDrivers();
                        return;
                    }else{
                        return;
                    }
            }
        }
        System.out.println(delete + " is not in the F1 championship");
    }
    @Override
    public void viewStatistics() {                                                      //Display the various statistics for a selected existing driver.
        sortDrivers();
        System.out.println("Select driver to statistics of ");
        printDriverList();
        input = s.nextLine().trim();
        for (Formula1Driver f1 : formula1drivers) {
            if (f1.getDriverName().toLowerCase().equals(input.toLowerCase())) {
                System.out.println("name: " + f1.getDriverName());
                System.out.println("location: " + f1.getDriverLocation());
                System.out.println("team: " + f1.getDriverTeam());
                System.out.println("no of races: " + f1.getNoOfRaces());
                System.out.println("points: " + f1.getPoints());
            }
        }
    }
    @Override
    public void changeDriver(){                                                       //Change the driver for an existing constructor team
        System.out.println("Select team to change driver  ");
        printDriverList();
        input = s.nextLine().trim();
        for(Formula1Driver f1 : formula1drivers) {
            if (f1.getDriverName().toLowerCase().equals(input.toLowerCase()) || f1.getDriverTeam().toLowerCase().equals(input.toLowerCase())) {   // user can enter either driver name or team name
                System.out.println("Set new driver for team  " + f1.getDriverTeam());
                input = s.nextLine().trim();
                if (input.isEmpty() || formula1drivers.stream().anyMatch(d -> d.getDriverName().equalsIgnoreCase(input))) {
                    System.out.println("Invalid or duplicate driver name");
                    return;
                }
                // A replacement driver starts with independent statistics.
                Formula1Driver replacement = new Formula1Driver(input, f1.getDriverLocation(), f1.getDriverTeam(), 0, new int[10]);
                formula1drivers.set(formula1drivers.indexOf(f1), replacement);
                sortDrivers();
                return;
            }
        }
    }
    @Override
    public void viewFormula1Table(){                                                   //Display the Formula 1 Driver Table
        sortDrivers();
        System.out.println("\n---------------- Scoreboard ----------------\n");
        System.out.println("Name\t\tTeam\t\tPoints\t1STs\t2NDs\t3RD\t ");
        for(Formula1Driver f1 : pointsSort){
            System.out.println( f1.getDriverName() + "\t" +
                                f1.getDriverTeam() + "\t\t" +
                                f1.getPoints() + "\t\t" +
                                f1.getPositions(0)+ "\t\t" +
                                f1.getPositions(1)+ "\t\t" +
                                f1.getPositions(2));

        }
    }
    @Override
    public void addacompletedRace() {                                                         //Add a race completed with its date and the positions that all the drivers achieved.
        System.out.println("Enter date of race in mm-dd-yyyy format: ");
        String dateInput = s.nextLine().trim();
        Date date;
        try{
            date = parseRaceDate(dateInput);
        }catch (ParseException ex){
            System.out.println("Invalid Date Format");
            return;
        }



        if (formula1drivers.isEmpty()) { System.out.println("Add drivers first"); return; }
        int i = 0;
        ArrayList<Formula1Driver> f1copy = new ArrayList<>(formula1drivers);
        ArrayList<Formula1Driver> racesPos = new ArrayList<>();
        while(i < formula1drivers.size()){
            for(Formula1Driver drivers : f1copy){
                System.out.println(drivers.getDriverName());
            }
            System.out.println("Enter driver who won position: " + (i+1));
            input = s.nextLine().trim();
            Formula1Driver selectedDriver = null;
            for(Formula1Driver f1 : formula1drivers){
                if(f1.getDriverName().toLowerCase().equals(input.toLowerCase()) && f1copy.contains(f1)){ //Checks if driver is in the league with a set position
                    selectedDriver = formula1drivers.get(formula1drivers.indexOf(f1));
                }
            }
            if(selectedDriver == null || formula1drivers.contains(selectedDriver) == false){
                System.out.println("Invalid Input");
            }else{
                racesPos.add(selectedDriver);
                f1copy.removeIf(Formula1Driver -> Formula1Driver.getDriverName().equalsIgnoreCase(input));
                i++;

                //verifying section;



            }
        }
        recordRace(date, racesPos);
    }

    @Override
    public void saveData() throws IOException{                                                  //Saving in a file of all the information entered by the user so far.

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("F1Championship.txt"))) {
            for (Formula1Driver driver : formula1drivers) out.writeObject(driver);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("Race.txt"))) {
            for (Race race : races) out.writeObject(race);
        }
        System.out.println("Championship saved successfully");
    }
    @Override
    public void loadData() throws  IOException,ClassNotFoundException{                                 //Load saved file
        ArrayList<Formula1Driver> loadedDrivers = new ArrayList<>();
        ArrayList<Race> loadedRaces = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("F1Championship.txt"))) {
            while (true) {
                try { loadedDrivers.add((Formula1Driver) in.readObject()); }
                catch (EOFException e) { break; }
            }
        }
        if (new File("Race.txt").exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("Race.txt"))) {
                while (true) {
                    try { loadedRaces.add((Race) in.readObject()); }
                    catch (EOFException e) { break; }
                }
            }
        }
        formula1drivers.clear();
        formula1drivers.addAll(loadedDrivers);
        races.clear();
        races.addAll(loadedRaces);
        sortDrivers();
        System.out.println("Drivers and races loaded successfully");
    }


    public void printDriverList() {
        for (int i = 0; i < formula1drivers.size(); i++) {
            System.out.println(i + 1 + ". " + formula1drivers.get(i).getDriverName() + " " + formula1drivers.get(i).getDriverTeam());
        }
    }



    public void sortDrivers(){
        pointsSort = new  ArrayList<>(formula1drivers); // makes sure all new drivers are updated before sorting

        Collections.sort(pointsSort, new Comparator<Formula1Driver>() {
            @Override
            public int compare(Formula1Driver o1, Formula1Driver o2) {
                if(o1.getPoints() > o2.getPoints()){
                    return -1;
                }else if (o1.getPoints() < o2.getPoints()){
                    return 1;
                }else{
                    if(o1.getPositions(0) >o2.getPositions(0)){
                        return -1;
                    }else if (o1.getPositions(0) <o2.getPositions(0)){
                        return 1;
                    }else{
                        return 0;
                    }
                }
            }
        });
        }




}


//References
//https://www.w3schools.com/java/java_encapsulation.asp
//https://www.geeksforgeeks.org/getter-and-setter-in-java/
//https://www.javatpoint.com/how-to-sort-an-array-in-java
//https://www.geeksforgeeks.org/arrays-sort-in-java-with-examples/