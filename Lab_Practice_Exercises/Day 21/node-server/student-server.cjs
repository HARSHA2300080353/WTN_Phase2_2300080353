const http = require("node:http");

const students = [
    {
        id: "STU1001",
        name: "Rahul Sharma",
        department: "CSE",
        marks: 85
    },
    {
        id: "STU1002",
        name: "Priya Reddy",
        department: "AI & DS",
        marks: 92
    },
    {
        id: "STU1003",
        name: "Arjun Kumar",
        department: "ECE",
        marks: 78
    }
];

const server = http.createServer((req, res) => {
    const pathname = new URL(
        req.url,
        "http://127.0.0.1:3002"
    ).pathname;

    console.log("Request received:", req.method, pathname);

    if (
        req.method === "GET" &&
        (pathname === "/" || pathname === "/students" ||
            pathname === "/students/")
    ) {
        res.writeHead(200, {
            "Content-Type": "application/json; charset=utf-8"
        });

        res.end(JSON.stringify(students, null, 2));
        return;
    }

    res.writeHead(404, {
        "Content-Type": "application/json"
    });

    res.end(
        JSON.stringify({
            message: "Endpoint not found"
        })
    );
});

server.listen(3002, "127.0.0.1", () => {
    console.log("Student JSON Server Started Successfully");
    console.log("http://127.0.0.1:3002/");
    console.log("http://127.0.0.1:3002/students");
});