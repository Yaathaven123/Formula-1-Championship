import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class gui extends  Formula1ChampionshipManager implements ActionListener {

    private Object[][] data;
    private String[] columnNames ={"Name","Team","Location","Points","1st","2nd","3rd"} ;
    private String[] driverColumn = {"Date ", "Position"};
    private String[] raceColumn = {"Date","1st","2nd","3rd"};

    private DefaultTableModel tableModel;
    private JTable jtable;
    private DefaultTableModel driverModel;
    private JTable driverTable;


    private JFrame frame = new JFrame();
    private JFrame j;
    private JFrame warning;
    private  JFrame driver;


    private JPanel panel = new JPanel();
    private JPanel panel2 = new JPanel();
    private JPanel panel3 = new JPanel();


    private JButton randomRace = new JButton("Generates a random race with random positions");
    private JButton calculatedRace = new JButton("Probability Race");
    private JButton displayRace = new JButton("View Races");
    private JButton search = new JButton("Search");
    private JButton refresh = new JButton("Reload");


    private JRadioButton rb1 = new JRadioButton("Ascending Order of points");
    private JRadioButton rb2 = new JRadioButton("Descending Order of points");
    private JCheckBox checkBox = new JCheckBox("Sort by number of 1st Position");

    private final JTextField text;
    private JLabel driverLabel = new JLabel();

    private  String searchInput;


    public static void openAndWait() {
        java.util.concurrent.CountDownLatch closed = new java.util.concurrent.CountDownLatch(1);
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                gui window = new gui();
                window.frame.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override public void windowClosed(java.awt.event.WindowEvent event) {
                        closed.countDown();
                    }
                });
            } catch (RuntimeException ex) {
                System.err.println("Unable to open GUI: " + ex.getMessage());
                closed.countDown();
            }
        });
        try { closed.await(); }
        catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
    }

    public gui(){

        //Table
        tableModel = readOnlyModel(convertData(pointsSort),columnNames);
        jtable = new JTable(tableModel);
        jtable.setBounds(0,0,800,400);
        panel.add(new JScrollPane(jtable));



        //Buttons
        ButtonGroup group = new ButtonGroup();
        group.add(rb1);
        group.add(rb2);


        rb2.setSelected(true);  // Drivers are sorted by points in descending order initially
        rb1.setBounds(20,700,150,50);
        rb1.addActionListener(this);
        panel2.add(rb1);
        rb2.setBounds(200,700,150,50);
        rb2.addActionListener(this);
        panel2.add(rb2);

        checkBox.addActionListener(this);
        panel2.add(checkBox);

        randomRace.setBounds(20,800,150,50);
        randomRace.addActionListener(this);
        panel2.add(randomRace);

        calculatedRace.setBounds(200,800,150,50);
        calculatedRace.addActionListener(this);
        panel2.add(calculatedRace);

        displayRace.setBounds(20,900,150,50);
        displayRace.addActionListener(this);
        panel2.add(displayRace);

        refresh.addActionListener(this);
        panel2.add(refresh);

        text = new JTextField(30);
        search.addActionListener(this);
        panel3.add(text);
        panel3.add(search);
        panel3.add(driverLabel);

        // JFrame setup
        frame.add(panel,BorderLayout.NORTH);
        frame.add(panel2,BorderLayout.CENTER);
        frame.add(panel3,BorderLayout.SOUTH);

        frame.setTitle("Formula 1 Championship");
        frame.setSize(900,700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);


    }



    private DefaultTableModel readOnlyModel(Object[][] rows, String[] columns) {
        return new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    //GUI methods

    public  Object[][] convertData(ArrayList<Formula1Driver> drivers){


        Object[][] data = new Object[drivers.size()][7];
        for(int i =0 ;i< drivers.size();i++){
            data[i][0] = drivers.get(i).getDriverName();
            data[i][1] = drivers.get(i).getDriverTeam();
            data[i][2] = drivers.get(i).getDriverLocation();
            data[i][3] = drivers.get(i).getPoints();
            data[i][4] = drivers.get(i).getPositions(0);
            data[i][5] = drivers.get(i).getPositions(1);
            data[i][6] = drivers.get(i).getPositions(2);

        }
        return  data;
    }

    public void  sortByFirst(){
        ArrayList<Formula1Driver> posSort = new ArrayList<>(formula1drivers);
        Collections.sort(posSort, new Comparator<Formula1Driver>() {
            @Override
            public int compare(Formula1Driver o1, Formula1Driver o2) {
                if(o1.getPositions(0) >o2.getPositions(0)){
                    return -1;
                }else if (o1.getPositions(0) <o2.getPositions(0)){
                    return 1;
                }else{
                    return 0;
                }

            }
        });
        jtable.setModel(readOnlyModel(convertData(posSort),columnNames));
    }




    private Date requestRaceDate() {
        if (formula1drivers.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Add drivers first.");
            return null;
        }
        String value = JOptionPane.showInputDialog(frame, "Enter date of race (mm-dd-yyyy)");
        if (value == null) return null;
        try { return parseRaceDate(value.trim()); }
        catch (ParseException e) {
            JOptionPane.showMessageDialog(frame, "Invalid date format", "Alert", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    public void generateRandomRace(){
        Date date = requestRaceDate();
        if (date == null) return;
        ArrayList<Formula1Driver> random = new ArrayList<>(formula1drivers);
        Collections.shuffle(random);
        recordRace(date, random);
        refreshStandings();
    }

    // Keep the original weighted starting-position approach, renormalised
    // when fewer than nine drivers are registered.
    static ArrayList<Formula1Driver> probabilityOrder(ArrayList<Formula1Driver> drivers, Random random) {
        ArrayList<Formula1Driver> starting = new ArrayList<>(drivers);
        Collections.shuffle(starting, random);
        if (starting.isEmpty()) return starting;
        int[] weights = {40, 30, 10, 10, 2, 2, 2, 2, 2};
        int total = 0;
        for (int i = 0; i < Math.min(weights.length, starting.size()); i++) total += weights[i];
        int draw = random.nextInt(total);
        int winnerIndex = 0;
        while (draw >= weights[winnerIndex]) draw -= weights[winnerIndex++];
        Formula1Driver winner = starting.remove(winnerIndex);
        Collections.shuffle(starting, random);
        starting.add(0, winner);
        return starting;
    }

    public void generateProbablisticRace(){
        Date date = requestRaceDate();
        if (date == null) return;
        recordRace(date, probabilityOrder(formula1drivers, new Random()));
        refreshStandings();
    }

    private void refreshStandings() {
        checkBox.setSelected(false);
        rb1.setEnabled(true);
        rb2.setEnabled(true);
        rb2.setSelected(true);
        jtable.setModel(readOnlyModel(convertData(pointsSort), columnNames));
    }

    public void searchDriver(){
        searchInput = text.getText().trim();
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Race r : races) {
            for (int i = 0; i < r.getRacers().size(); i++) {
                if (r.getRacers().get(i).getDriverName().equalsIgnoreCase(searchInput)) {
                    rows.add(new Object[]{r.getDate(), i + 1});
                }
            }
        }
        rows.sort(Comparator.comparing(row -> (Date) row[0]));
        boolean registered = formula1drivers.stream().anyMatch(d -> d.getDriverName().equalsIgnoreCase(searchInput));
        text.setText("");
        if (!registered && rows.isEmpty()) {
            driverLabel.setText("Driver not found");
            return;
        }
        driverLabel.setText(searchInput);
        driver = new JFrame("Driver Info");
        driverModel = readOnlyModel(rows.toArray(new Object[0][]), driverColumn);
        driverTable = new JTable(driverModel);
        driver.add(new JScrollPane(driverTable));
        driver.setSize(400,300);
        driver.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        driver.setVisible(true);
    }

    public void showRaces(){
        ArrayList<Race> dateSorted = new ArrayList<>(races);
        Collections.sort(dateSorted, new Comparator<Race>() {
            @Override
            public int compare(Race o1, Race o2) {
                if(o1.getDate() == null || o2.getDate() == null){
                    return 0;
                }
                return o1.getDate().compareTo(o2.getDate());
            }
        });

        //sorted
        Object[][] data = new Object[dateSorted.size()][4];
        int i =0;
        for(Race r : dateSorted){
            ArrayList<Formula1Driver> racers = r.getRacers();
            data[i][0] = r.getDate();
            data[i][1] = racers.size() > 0 ? racers.get(0).getDriverName() : "-";
            data[i][2] = racers.size() > 1 ? racers.get(1).getDriverName() : "-";
            data[i][3] = racers.size() > 2 ? racers.get(2).getDriverName() : "-";
            i++;
        }
        jtable.setModel(readOnlyModel(data,raceColumn));
    }





    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == randomRace){
            generateRandomRace();
        }else if(e.getSource() == displayRace){
            showRaces();
        }else if(e.getSource() == checkBox){
            if(checkBox.isSelected() == true){
                sortByFirst();
                rb1.setEnabled(false);
                rb2.setEnabled(false);
            }else if (checkBox.isSelected() == false){
                rb1.setEnabled(true);
                rb2.setEnabled(true);
                jtable.setModel(readOnlyModel(convertData(pointsSort),columnNames));
            }
        }else if(e.getSource() == search){
            searchDriver();
        }else if(e.getSource() == rb1){
            ArrayList<Formula1Driver> duplicate = new ArrayList<>(pointsSort);
            Collections.reverse(duplicate);
            jtable.setModel(readOnlyModel(convertData(duplicate),columnNames));
        }else if(e.getSource() == rb2){
            jtable.setModel(readOnlyModel(convertData(pointsSort),columnNames));
        }else if(e.getSource() == refresh){
            jtable.setModel(readOnlyModel(convertData(pointsSort),columnNames));
            checkBox.setSelected(false);
            rb1.setEnabled(true);
            rb2.setEnabled(true);
            rb2.setSelected(true);
        }
        else if(e.getSource() == calculatedRace){
            generateProbablisticRace();
        }

    }

    public int[] autoArray(int times,int value){
        int[] a = new int[times];
        for(int i = 0;i<a.length;i++){
            a[i] = value;
        }
        return  a;
    }
}






//References
//https://introcs.cs.princeton.edu/java/15inout/GUI.java.html
//https://stackoverflow.com/questions/24843611/how-to-move-jbuttons-and-jlabels-position-in-a-jpanel-jframe
//https://stackoverflow.com/questions/284899/how-do-you-add-an-actionlistener-onto-a-jbutton-in-java


