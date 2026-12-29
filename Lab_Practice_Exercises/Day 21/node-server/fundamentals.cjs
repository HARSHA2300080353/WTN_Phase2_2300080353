const fs = require("node:fs");
const path = require("node:path");

const students = require("./student-utils.cjs");

async function demonstrateFundamentals() {
    console.log("===== NODE.JS MODULES =====");

    console.log("Imported student records:", students);

    console.log("\n===== BUFFERS =====");

    const buffer = Buffer.from("Student Management");

    console.log("Buffer:", buffer);
    console.log("Decoded text:", buffer.toString());
    console.log("Buffer size:", buffer.length, "bytes");

    console.log("\n===== FILE SYSTEM =====");

    const filePath = path.join(__dirname, "sample-students.txt");

    fs.writeFileSync(
        filePath,
        students.map((student) => student.name).join("\n"),
        "utf8"
    );

    console.log("File created successfully");

    const content = fs.readFileSync(filePath, "utf8");

    console.log("File content:\n" + content);

    console.log("\n===== STREAMS =====");

    const readStream = fs.createReadStream(filePath, {
        encoding: "utf8",
        highWaterMark: 12
    });

    for await (const chunk of readStream) {
        console.log("Received chunk:", JSON.stringify(chunk));
    }

    console.log("Stream reading completed");
}

demonstrateFundamentals().catch((error) => {
    console.error(error);
    process.exitCode = 1;
});