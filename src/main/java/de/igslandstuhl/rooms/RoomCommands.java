package de.igslandstuhl.rooms;

import java.sql.SQLException;
import java.util.Arrays;

import de.igslandstuhl.database.api.Room;
import de.igslandstuhl.database.server.commands.Command;
import de.igslandstuhl.database.server.commands.CommandDescription;
import de.igslandstuhl.database.utils.CommonUtils;

public class RoomCommands {
    private static String argsPart(String[] args, int start, int end) {
        return Arrays.stream(Arrays.copyOfRange(args, start, end)).reduce("", (s1,s2) -> s1+" "+s2).replaceFirst(" ", "");
    }
    static void register() {
        // Room commands
        Command.registerCommand("list-rooms", (args) -> {
            try {
                Room.fetchAll();
            } catch (SQLException e) {
                return "Error while trying to access database:\n" + CommonUtils.getStacktrace(e);
            }
            return Room.getRooms().keySet().stream().reduce("Rooms:", (s1, s2) -> s1 + "\n" + s2);
        }, new CommandDescription("list-rooms", "Lists all available rooms", "list-rooms"));
        Command.registerCommand("get-room-level", (args) -> {
            if (args.length < 1) return "Usage: get-room-level [room]";
            Room room = Room.getRoom(argsPart(args, 0, args.length));
            if (room == null) return "Room not found. Try list-rooms for a list of available rooms";
            return "Room " + room.getLabel() + " has access level " + room.getMinimumLevel();
        }, new CommandDescription("get-room-level", "Gets the minimum level required to access a room", "get-room-level [room]"));
        Command.registerCommand("set-room-level", (args) -> {
            if (args.length < 2) return "Usage: set-room-level [room] [level]";
            Room room = Room.getRoom(argsPart(args, 0, args.length-1));
            if (room == null) return "Room not found. Try list-rooms for a list of available rooms";
            int level;
            try {
                level = Integer.parseInt(args[args.length - 1]);
            } catch (NumberFormatException e) {
                return args[1] + " is not a valid number.";
            }
            try {
                room.setMinimumLevel(level);
            } catch (SQLException e) {
                return "Error while trying to access database: \n" + CommonUtils.getStacktrace(e);
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            }
            return "Successfully changed room level";
        }, new CommandDescription("set-room-level", "Sets the minimum level required to access a room", "set-room-level [room] [level]"));
        Command.registerCommand("add-room", (args) -> {
            if (args.length < 2) return "Usage: add-room [room] [level]";
            if (Room.getRoom(args[0]) != null) return "Room already present";

            try {
                String label = argsPart(args, 0, args.length-1);
                int level = Integer.parseInt(args[args.length-1]);

                Room.addRoom(label, level);
            } catch (NumberFormatException e) {
                return args[args.length - 1] + " is not a valid number.";
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
            return "Room successfully added";
        }, new CommandDescription("add-room", "Adds a new room", "add-room [room] [level]"));
        Command.registerCommand("remove-room", (args) -> {
            if (args.length < 1) return "Usage: remove-room [room]";

            Room room = Room.getRoom(argsPart(args, 0, args.length));
            try {
                room.delete();
            } catch (SQLException e) {
                return "Error while trying to access database: \n" + CommonUtils.getStacktrace(e);
            }
            return "Room successfully deleted";
        }, new CommandDescription("remove-room", "Removes a room", "remove-room [room]"));
    }
}
