const API_URL = "http://localhost:8080/api/books";
let scannedStudentId = null;
let html5QrCode = null;
let isScanning = false;



// Load books on page load
window.onload = function () {
    loadBooks();
    loadDashboard();
    // loadStudents();

};


function loadBooks() {
    fetch(API_URL)
        .then(res => res.json())
        .then(data => renderBooks(data));
}

function renderBooks(data) {
    const table = document.getElementById("bookTable");
    table.innerHTML = "";

    data.forEach(book => {
        const statusBadge = book.issued
            ? `<span class="badge bg-danger">Issued</span>`
            : `<span class="badge bg-success">Available</span>`;

        table.innerHTML += `
            <tr>
                <td>${book.id}</td>
                <td>${book.title}</td>
                <td>${book.author}</td>
                <td>${statusBadge}</td>
                <td>
                    <img src="http://localhost:8080/api/books/qrcode/${book.id}"
                         width="50" height="50" />
                </td>
            </tr>
        `;
    });
}


// -------------------
// 2️⃣ Issue Book
// -------------------
function issueBook(id) {
    fetch(`${API_URL}/issue/${id}`, { method: "PUT" })
        .then(() => {
            loadBooks();
            loadDashboard(); // ✅ AFTER API completes
        })
        .catch(err => showToast("Error issuing book"));
}


// -------------------
// 3️⃣ Return Book
// -------------------
function returnBook(id) {
    fetch(`${API_URL}/return/${id}`, { method: "PUT" })
        .then(() => {
            loadBooks();
            loadDashboard(); // ✅ AFTER API completes
        })
        .catch(err => showToast("Error returning book"));
}


// -------------------
// 4️⃣ Add Book
// -------------------
document.addEventListener("DOMContentLoaded", () => {

    document.getElementById("bookForm").addEventListener("submit", function (e) {
        e.preventDefault();

        const newBook = {
            title: document.getElementById("title").value.trim(),
            author: document.getElementById("author").value.trim()
        };

        if (!newBook.title || !newBook.author) {
            showToast("Please fill all fields", "warning");
            return;
        }

        fetch(API_URL, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(newBook)
        })
            .then(res => {
                if (!res.ok) throw new Error("Failed to add book");
                return res.json();
            })
            .then(() => {
                showToast("✅ Book added successfully!");
                document.getElementById("bookForm").reset();
                loadBooks();
                loadDashboard();
            })
            .catch(err => {
                showToast("❌ Error adding book", "error");
                console.error(err);
            });
    });

});




// -------------------
// 5️⃣ Start QR Scan
// -------------------
function startBookScan() {

    if (!scannedStudentId) {
        showToast("Please scan student QR first", "warning");
        return;
    }

    startCameraScan(qrText => {

        if (!qrText.startsWith("BOOK_ID:")) return;

        const bookId = qrText.split("BOOK_ID:")[1];

        fetch(`http://localhost:8080/api/books/${bookId}`)
            .then(res => res.json())
            .then(book => {
                return fetch(
                    `${API_URL}/issue/${bookId}?studentId=${scannedStudentId}`,
                    { method: "PUT" }
                ).then(res => {
                    if (!res.ok) {
                        return res.text().then(msg => { throw new Error(msg); });
                    }
                    return book;
                });
            })
            .then(book => {
                showToast(
                    `✅ Book Issued: ${book.title}`,
                    "success"
                );
                scannedStudentId = null;
                loadBooks();
                loadDashboard();
                stopCamera();
            })
            .catch(err => {
                showToast("Book cannot be issued", "error");
                stopCamera();
            });
    });
}


// -------------------
// 🔎 Search Books
// -------------------
function searchBooks() {
    const title = document.getElementById("searchInput").value;

    if (title.trim() === "") {
        loadBooks(); // reload all books
        return;
    }

    fetch(`${API_URL}/search?title=${title}`)
        .then(res => res.json())
        .then(data => renderBooks(data))
        .catch(err => showToast("Error searching books"));
}

function loadDashboard() {
    fetch(`${API_URL}/dashboard`)
        .then(res => res.json())
        .then(data => {
            document.getElementById("totalBooks").innerText = data.total;
            document.getElementById("issuedBooks").innerText = data.issued;
            document.getElementById("availableBooks").innerText = data.available;
        });
}

function startStudentScan() {
    startCameraScan(qrText => {

        if (!qrText.startsWith("STUDENT_ID:")) return;

        const studentId = qrText.split("STUDENT_ID:")[1];

        fetch(`http://localhost:8080/api/students/${studentId}`)
            .then(res => res.json())
            .then(student => {
                scannedStudentId = studentId;
                showToast(
                    `👨‍🎓 Student Selected: ${student.name} (${student.rollNo})`,
                    "info"
                );
                stopCamera();
            })
            .catch(() => {
                showToast("❌ Unable to identify student", "error");
                stopCamera();
            });
    });
}


function startReturnScan() {

    if (!scannedStudentId) {
        showToast("Please scan student QR first", "warning");
        return;
    }

    startCameraScan(qrText => {

        if (!qrText.startsWith("BOOK_ID:")) return;

        const bookId = qrText.split("BOOK_ID:")[1];

        fetch(`http://localhost:8080/api/books/${bookId}`)
            .then(res => res.json())
            .then(book => {
                return fetch(
                    `${API_URL}/return/${bookId}?studentId=${scannedStudentId}`,
                    { method: "PUT" }
                ).then(res => {
                    if (!res.ok) {
                        return res.text().then(msg => { throw new Error(msg); });
                    }
                    return book;
                });
            })
            .then(book => {
                showToast(
                    `📘 Book Returned: ${book.title}`,
                    "success"
                );
                scannedStudentId = null;
                loadBooks();
                loadDashboard();
                stopCamera();
            })
            .catch(err => {
                showToast("Book return failed", "error");
                stopCamera();
            });
    });
}





function startCameraScan(onSuccess) {

    if (isScanning) {
        console.log("Camera already running");
        return;
    }

    isScanning = true;

    if (!html5QrCode) {
        html5QrCode = new Html5Qrcode("preview");
    }

    Html5Qrcode.getCameras()
        .then(cameras => {
            if (!cameras || cameras.length === 0) {
                showToast("No camera found");
                isScanning = false;
                return;
            }

            const cameraId = cameras[0].id;

            html5QrCode.start(
                cameraId,
                { fps: 10, qrbox: 250 },
                qrText => {
                    onSuccess(qrText);
                },
                errorMessage => {
                    // ignore continuous scan errors
                }
            );
        })
        .catch(err => {
            showToast("Unable to access camera. Please allow camera permission.", "error");
            isScanning = false;
        });
}



function stopCamera() {
    if (!html5QrCode || !isScanning) return;

    html5QrCode.stop()
        .then(() => {
            isScanning = false;
            console.log("Camera stopped");
        })
        .catch(err => {
            console.error("Stop camera error:", err);
            isScanning = false;
        });
}

document.getElementById("studentForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const student = {
        name: document.getElementById("studentName").value,
        rollNo: document.getElementById("rollNo").value,
        department: document.getElementById("department").value
    };

    fetch("http://localhost:8080/api/students", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(student)
    })
        .then(res => res.json())
        .then(data => {
            showToast("Student added successfully!\nID: " + data.id);
            document.getElementById("studentForm").reset();
        })
        .catch(err => showToast("Error adding student"));
});



function loadStudents() {
    fetch("http://localhost:8080/api/students")
        .then(res => res.json())
        .then(data => {
            const table = document.getElementById("studentTable");
            table.innerHTML = "";

            data.forEach(s => {
                table.innerHTML += `
                    <tr>
                        <td>${s.id}</td>
                        <td>${s.name}</td>
                        <td>${s.rollNo}</td>
                        <td>
                            <img src="http://localhost:8080/api/students/qrcode/${s.id}" width="80"/>
                        </td>
                    </tr>`;
            });
        });
}

function showToast(message, type = "info") {
    const toastEl = document.getElementById("appToast");
    const toastMsg = document.getElementById("toastMessage");

    toastMsg.innerText = message;

    toastEl.classList.remove(
        "bg-success",
        "bg-danger",
        "bg-warning",
        "bg-info"
    );

    const bgClass =
        type === "success" ? "bg-success" :
            type === "error"   ? "bg-danger"  :
                type === "warning" ? "bg-warning" :
                    "bg-info";

    toastEl.classList.add(bgClass);

    new bootstrap.Toast(toastEl, { delay: 7000 }).show();
}

