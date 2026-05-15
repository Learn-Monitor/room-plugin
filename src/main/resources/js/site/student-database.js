async function fetchRooms() {
    const rooms = await fetchJson('/rooms');
    return rooms;
}
async function getStudentsByRoom(room) {
    return await getJsonWithPost('/get-students-by-room', { room });
}
async function updateRoom(studentId, room) {
    return await post('/update-room', { studentId, room });
}
async function populateRoomStudentList(room) {
    const students = await getStudentsByRoom(room);

    const studentTable = document.getElementById("roomStudentTableBody");
    studentTable.innerHTML = ""; // clear previous rows
    students.forEach(student => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td class="student-name">${student.name}</td>
            <td class="student-action-required">${student.actionRequired ? "Ja" : "Nein"}</td>
            <td class="student-action"><button onclick="viewStudent(${student.id})">Bearbeiten</button></td>
        `;
        studentTable.appendChild(row);
    });
}
async function populateRoomSelect(roomSelectId) {
    const roomSelect = document.getElementById(roomSelectId);
    roomSelect.innerHTML = ""; // clear previous options if any
    const rooms = await fetchRooms();
    rooms.forEach(room => {
        const option = document.createElement('option');
        option.value = room.label;
        option.textContent = room.label;
        roomSelect.appendChild(option);
    });
}
async function populateRoomSelectWithLevel(roomSelectId, graduationLevel) {
    const roomSelect = document.getElementById(roomSelectId);
    roomSelect.innerHTML = ""; // clear previous options if any
    const rooms = await fetchRooms();
    rooms.forEach(room => {
        if (room.minimumLevel <= graduationLevel){
            const option = document.createElement('option');
            option.value = room.label;
            option.textContent = room.label;
            roomSelect.appendChild(option);
        }
    });
}
function populateStudentRowWithRoom(e) {
    const row = e.detail.row;
    const student = e.detail.student;
    row.innerHTML += `
        <td class="student-room">${student.room}</td>
    `;
}
function addRoomHeader(table) {
    const header = document.getElementById(table).querySelector("thead tr");
    const th = document.createElement("th");
    th.textContent = "Raum";
    header.appendChild(th);
}
document.addEventListener('populate-partner-row', populateStudentRowWithRoom);
document.addEventListener('populate-teacher-class-row', populateStudentRowWithRoom);
document.addEventListener('populate-student-row', populateStudentRowWithRoom);
document.addEventListener('teacher-dashboard-load', (e) => {
    populateRoomSelect('roomSelect');
    document.getElementById('roomSelect').addEventListener('change', (e) => populateRoomStudentList(e.target.value));
    populateRoomStudentList(document.getElementById('roomSelect').value); // Trigger initial load
    addRoomHeader("studentTable");
});
document.addEventListener('student-dashboard-load', (e) => {

    // Show rooms
    populateRoomSelectWithLevel('room', studentData.graduationLevel);

    // Wait for the browser to render (next tick)
    setTimeout(() => {
        // Set room select value to current room
        if (studentData.currentRoom && studentData.currentRoom.label) {
            roomSelect.value = studentData.currentRoom.label;
        }
    }, 0);

    const roomSelect = document.getElementById('room');
    roomSelect.addEventListener('change', async () => updateRoom(studentData.id, roomSelect.value));

})