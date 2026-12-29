const BASE_URL = "/api/students";

async function request(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        const error = await response.json().catch(() => null);

        throw new Error(
            error?.message || `Request failed (${response.status})`
        );
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

export function getStudents() {
    return request(BASE_URL);
}

export function addStudent(student) {
    return request(BASE_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(student),
    });
}

export function updateStudent(id, student) {
    return request(`${BASE_URL}/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json",
        },
        body: JSON.stringify(student),
    });
}

export function deleteStudent(id) {
    return request(`${BASE_URL}/${id}`, {
        method: "DELETE",
    });
}