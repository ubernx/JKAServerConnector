The following CLI utility is a Jedi Academy Launcher which exploits the feature of autoexec config in order to inject certain instructions externally.


Before usage:
- Change the variables GAME_DIRECTORY, CONFIG_DIRECTORY, EXECUTABLE_PATH, EXECUTABLE_NAME accordingly to your game directory, since those are assigned manually.
- Compile the code into a .jar file and execute it either via a terminal, or a connected .bat or .exe.
- All the files, including the .exe, the .jar itself, and svfav.txt must be located in the same folder.

Following commands are available:

- /launch:                         launches JKA
- /connect <IP or favorite>:       launches JKA and automatically connects you to a chosen IP, or chosen favorite from "svfav.txt"
- /createconfig <name> <script>:   unlike /writeconfig in JKA which stores the entire config at once, the content of the config will be only <script>
- /removeconfig <name>:            deletes the config that was selected based off its name
- /console:                        shuts the utility down while the terminal is still on, allowing to use ingame commands from that terminal
- /guntimenudge <ping>:            creates a config vstrmercJava.cfg, which stores adjusted timenudge values for the corresponding ping value in order to eliminate shot delay (ye im aware its ridiculous to code it that way, yet it works)
  
- /addfavorite <abbreviation> <server name> <server IP>: stores your favorite servers into svfav.txt, which can be called via the /connect <abbreviation> or /connect <server name>, use spaces only for separation!         
