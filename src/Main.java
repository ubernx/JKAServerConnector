import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;
import java.util.Optional;

public class Main {

    private static final String GAME_DIRECTORY = "C:\\Program Files (x86)\\Steam\\steamapps\\common\\Jedi Academy\\GameData";
    private static final String CONFIG_DIRECTORY = GAME_DIRECTORY + "\\mayajk";
    private static final String EXECUTABLE_PATH = GAME_DIRECTORY + "\\mayajk.x86.exe";
    private static final String EXECUTABLE_NAME = "mayajk.x86.exe";
    private static final String FAVORITES_FILENAME = "svfav.txt";
    private static final String CONFIG_EXTENSION = ".cfg";
    private static final String AUTOEXEC_FILENAME = "autoexec" + CONFIG_EXTENSION;
    private static final String GUN_TIMENUDGE_FILENAME = "vstrmercJava" + CONFIG_EXTENSION;
    private static final String CONNECT_COMMAND_PREFIX = "wait 3;writeconfig autoexec;wait 3;connect ";
    private static final String CMD_LAUNCH = "/launch";
    private static final String CMD_CONNECT = "/connect";
    private static final String CMD_CONNECT_INFO = "Usage: connect <ip>";
    private static final String CMD_CREATE_CONFIG = "/createconfig";
    private static final String CMD_CREATE_CONFIG_INFO = "Usage: createconfig <name> <script>";
    private static final String CMD_REMOVE_CONFIG = "/removeconfig";
    private static final String CMD_REMOVE_CONFIG_INFO = "Usage: removeconfig <name>";
    private static final String CMD_CONSOLE = "/console";
    private static final String CMD_QUIT = "/quit";
    private static final String CMD_ADD_FAVORITES = "/addfavorite";
    private static final String CMD_ADD_FAVORITES_INFO = "Usage: addfavorites <synonym> <server name> <server ip>";
    private static final String CMD_GUNTIMENUDGE = "/guntimenudge";
    private static final String CMD_GUNTIMENUDGE_INFO = "Usage: guntimenudge <ping>";
    private static final String CMD_UNKNOWN = "Unknown command: ";

    static Scanner input = new Scanner(System.in);


    public static void main(String[] args) {
        int i = 0;
        do {
            String userInput = input.nextLine().trim();
            String[] userInputCMD = userInput.split(" ", 2);
            String[] userInputValues = new String[0];

            if (userInputCMD.length == 2) {

                userInputValues = userInputCMD[1].split(" ", 2);
            }

            switch (userInputCMD[0].toLowerCase()) {
                case CMD_LAUNCH -> launchJKA();

                case CMD_CONNECT -> {
                    if (userInputValues.length >= 1) {
                        writeAutoExec(userInputValues[0]);
                    } else {
                        System.out.println(CMD_CONNECT_INFO);
                    }
                }

                case CMD_CREATE_CONFIG -> {
                    if (userInputValues.length >= 2) {
                        createConfig(userInputValues[0], userInputValues[1]);
                    } else {
                        System.out.println(CMD_CREATE_CONFIG_INFO);
                    }
                }

                case CMD_REMOVE_CONFIG -> {
                    if (userInputValues.length >= 1) {
                        removeConfig(userInputValues[0]);
                    } else {
                        System.out.println(CMD_REMOVE_CONFIG_INFO);
                    }
                }

                case CMD_CONSOLE -> i = 1;

                case CMD_ADD_FAVORITES -> {
                    if (userInputCMD.length >= 2) {
                        addFavorites(userInputCMD[1]);
                    } else {
                        System.out.println(CMD_ADD_FAVORITES_INFO);
                    }
                }

                case CMD_GUNTIMENUDGE -> {
                    if (userInputValues.length >= 1 && userInputValues[0].matches(".*\\d.*")){
                        createConfig(GUN_TIMENUDGE_FILENAME, gunTimeNudge(userInputValues[0]));
                    } else {
                        System.out.println(CMD_GUNTIMENUDGE_INFO);
                    }
                }

                case CMD_QUIT -> {
                    quit();
                    i = 1;
                }

                default -> System.out.println(CMD_UNKNOWN + userInput);
            }

        } while (i != 1);

        input.close();
        System.exit(0);
    }

    static void createConfig(String fileName, String script) {

        fileName += CONFIG_EXTENSION;

        File file = new File(CONFIG_DIRECTORY, fileName);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(script);

            System.out.println("Config file written to: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write config file: " + e.getMessage());
        }
    }

    static void removeConfig(String fileName) {

        fileName += CONFIG_EXTENSION;
        File file = new File(CONFIG_DIRECTORY, fileName);
        boolean fileExists = file.exists();

        if (fileExists) {

            if (file.delete()) {

                System.out.println("File deleted: " + file.getAbsolutePath());

            } else {

                System.err.println("Failed to delete the file.");

            }
        } else {

            System.out.println("No such file exists. Skipping deletion.");

        }

    }

    static String getFavorite(String choice) {
        int j = -1;
        String[] favoritesList = importFavorites().split("\\|");
        String[] tokens;
        String toReturn = "";

        for(int i = 0; i < favoritesList.length; i++) {
            if(favoritesList[i].contains(choice) && !choice.matches(".*\\d.*")) {
                j = i;
            }
        }

        try {
            tokens = favoritesList[j].split(" ");
            toReturn = tokens[tokens.length - 1];
        } catch (Exception e) {
            System.out.println("Failed to find IP of chosen favorite");
        }


        return toReturn;
    }

    static String importFavorites() {
        String data = "";
        try {
            File myConfig = new File(FAVORITES_FILENAME);
            Scanner fileReader = new Scanner(myConfig);
            while (fileReader.hasNextLine()) {
                data += fileReader.nextLine() + "|" ;
            }
            fileReader.close();
        } catch (Exception e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }

        return data;
    }

    static void addFavorites(String userInput) {

        File file = new File(FAVORITES_FILENAME);

        try (FileWriter writer = new FileWriter(file, true)) {
            writer.write(userInput + System.lineSeparator());
            System.out.println("Config file appended to: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write config file: " + e.getMessage());
        }

    }

    static void writeAutoExec(String favorite) {

        String serverAddress = CONNECT_COMMAND_PREFIX + favorite;

        if (!favorite.matches(".*\\d.*")) {
            serverAddress = CONNECT_COMMAND_PREFIX + getFavorite(favorite);
        }

        File file = new File(CONFIG_DIRECTORY, AUTOEXEC_FILENAME);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(serverAddress);
            System.out.println("Config file written to: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write config file: " + e.getMessage());
        }

        launchJKA();
    }

    static void launchJKA() {
        try {
            ProcessBuilder builder = new ProcessBuilder(EXECUTABLE_PATH);
            builder.inheritIO();
            builder.directory(new File(GAME_DIRECTORY));
            builder.start();

            System.out.println("Game started.");
        } catch (IOException e) {
            System.err.println("Error starting the game: " + e.getMessage());
        }
    }

    static void quit() {
        ProcessHandle.allProcesses().filter(ProcessHandle::isAlive).forEach(process -> {Optional<String> commandOpt = process.info().command();
            if (commandOpt.isPresent()) {
                String command = commandOpt.get().toLowerCase();
                if (command.endsWith(EXECUTABLE_NAME.toLowerCase())) {
                    boolean terminated = process.destroy();
                    if (terminated) {
                        System.out.println("Terminated process: PID " + process.pid());
                    } else {
                        System.err.println("Failed to terminate: PID " + process.pid());
                    }
                }
            }
        });
    }

    static String gunTimeNudge(String Value) {

        int ping = Integer.parseInt(Value);

        String toReturn =   "set nxweapnext cg_thirdperson 1;weapnext;seta cg_nopredict 0;seta cl_timenudge -"+ (ping + 40) +";bind mouse2 +altattack;bind mouse1 +attack\n" +
                "set nxweapprev cg_thirdperson 1;weapprev;seta cg_nopredict 0;seta cl_timenudge -"+ (ping + 40) +";bind mouse2 +altattack;bind mouse1 +attack\n" +
                "set nxweapon2 cg_thirdperson 1;weapon 2;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 60) +";seta cg_nopredict 0\n" +
                "set nxweapon3 cg_thirdperson 1;weapon 3;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 60) +";seta cg_nopredict 0\n" +
                "set nxweapon4 cg_thirdperson 0;weapon 4;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "set nxweapon5 cg_thirdperson 1;weapon 5;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "set nxweapon6 cg_thirdperson 1;weapon 6;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "set nxweapon7 cg_thirdperson 1;weapon 7;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 60) +";seta cg_nopredict 0\n" +
                "set nxweapon8 cg_thirdperson 1;weapon 8;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "set nxweapon9 cg_thirdperson 1;weapon 9;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "set nxweapon13 cg_thirdperson 1;weapon 13;bind mouse2 +altattack;cl_timenudge -"+ (ping + 20) +";bind mouse1 +attack;cl_timenudge -"+ (ping + 60) +";seta cl_timenudge -"+ (ping + 20) +";seta cg_nopredict 0\n" +
                "set nxweapon14 cg_thirdperson 1;weapon stun;bind mouse2 +altattack;bind mouse1 +attack;seta cl_timenudge -"+ (ping + 40) +";seta cg_nopredict 0\n" +
                "bind 1 vstr nxweapon2\n" +
                "bind x vstr nxweapon7\n" +
                "bind y vstr nxweapon3\n" +
                "bind < vstr nxweapon14\n" +
                "bind f vstr nxweapon6\n" +
                "bind g vstr nxweapon8\n" +
                "bind ctrl vstr nxweapon9\n" +
                "bind v vstr nxweapon13\n" +
                "bind b vstr nxweapon5\n" +
                "bind q vstr nxweapon4\n" +
                "bind mwheelup vstr nxweapprev\n" +
                "bind mwheeldown vstr nxweapnext \n" +
                "seta cg_crosshairsize 8\n" +
                "seta cg_crosshairscope 1\n" +
                "seta cg_disruptornew 1\n" +
                "seta cg_disruptorspiral 1\n" +
                "seta cg_disruptorspiralcolor 5\n" +
                "seta cg_disruptorcorecolor 5\n" +
                "seta cg_zoomFov 48\n" +
                "seta cg_dynamicCrosshair 1";


        return toReturn;
    }

}