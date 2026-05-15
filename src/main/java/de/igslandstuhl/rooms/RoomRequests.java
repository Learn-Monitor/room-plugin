package de.igslandstuhl.rooms;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.igslandstuhl.database.Registry;
import de.igslandstuhl.database.api.Student;
import de.igslandstuhl.database.api.SubjectRequest;
import de.igslandstuhl.database.server.webserver.AccessLevel;
import de.igslandstuhl.database.server.webserver.ContentType;
import de.igslandstuhl.database.server.webserver.handlers.HttpHandler;
import de.igslandstuhl.database.server.webserver.handlers.PostRequestHandler;
import de.igslandstuhl.database.server.webserver.requests.PostRequest;
import de.igslandstuhl.database.server.webserver.responses.PostResponse;
import de.igslandstuhl.database.utils.CommonUtils;
import de.igslandstuhl.database.utils.JSONUtils;
import de.igslandstuhl.rooms.api.Room;

public class RoomRequests {
    private static Room getRoom(PostRequest rq) {
        return Room.getRoom(rq.getString("room"));
    }
    public static void register() {
        HttpHandler.registerPostRequestHandler("/add-rooms", AccessLevel.ADMIN, (rq) ->
            PostRequestHandler.handleBatchInsertCSV(rq, "rooms", ContentType.JSON, t -> {
                try {
                    return Room.generateRoomsFromCSV(t);
                } catch (SQLException e) {
                    throw new IllegalStateException(e);
                }
            }, Arrays::toString)
        );
        HttpHandler.registerPostRequestHandler("/update-room", AccessLevel.USER, (rq) -> {
            Student student = rq.getCurrentStudent();
            if (student == null) return PostResponse.unauthorized(rq);
            Room room = getRoom(rq);
            if (room == null) return PostResponse.badRequest("Room not found", rq);
            room.setCurrentRoom(student);
            return PostResponse.ok("Changed current room", ContentType.TEXT_PLAIN, rq);
        });
        HttpHandler.registerPostRequestHandler("/get-students-by-room", AccessLevel.TEACHER, (rq) -> {
            Room room = getRoom(rq);
            List<Student> students = new ArrayList<>(room.getCurrentStudents());
            return PostResponse.ok(
                JSONUtils.toJSON(students, (student, builder) -> {
                    builder
                    .addProperty("id", student.getId())
                    .addProperty("name", student.getFirstName() + " " + student.getLastName())
                    .addProperty("actionRequired", student.isActionRequired())
                    .addProperty("graduationLevel", student.getGraduationLevel())
                    .addProperty("room", Room.getCurrentRoom(student) != null ? Room.getCurrentRoom(student).getLabel() : "None");
                    if (rq.getJson().containsKey("subjectId") && rq.getSubject() != null) {
                        Set<SubjectRequest> subjectRequests = student.getCurrentRequests(rq.getSubject());
                        builder.addProperty("experiment",subjectRequests.stream().anyMatch(r -> r == SubjectRequest.EXPERIMENT))
                        .addProperty("help", subjectRequests.stream().anyMatch(r -> r == SubjectRequest.HELP))
                        .addProperty("test", subjectRequests.stream().anyMatch(r -> r == SubjectRequest.EXAM))
                        .addProperty("partner", subjectRequests.stream().anyMatch(r -> r == SubjectRequest.PARTNER));
                    }
                }),
                ContentType.JSON, rq
            );
        });
        Registry.sqlRequestHandlerRegistry().register("rooms", (user) -> {
            try {
                Room.fetchAllIfNotExists();
            } catch (SQLException e) {
                return "Error while trying to access database:\n" + CommonUtils.getStacktrace(e);
            }
            return new HashSet<>(Room.getRooms().values()).toString();
        });
    }
}
