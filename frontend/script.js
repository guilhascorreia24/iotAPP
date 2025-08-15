const API_LATEST = `${window._env_.API_URL}/api/sensors/latest`;
const API_CRITICAL = `${window._env_.API_URL}/api/sensors/criticalevents`;

let currentApi = API_LATEST;

async function fetchSensorData() {
    try {
        const response = await fetch(currentApi);
        const data = await response.json();
        renderTable(data);
    } catch (error) {
        console.error("Error fetching sensor data:", error);
    }
}

function renderTable(data) {
    const tbody = document.querySelector("#sensor-table tbody");
    tbody.innerHTML = ""; // clear old data

    data.forEach(sensor => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${sensor.deviceID}</td>
            <td>${sensor.deviceType}</td>
            <td>${sensor.value}</td>
            <td>${sensor.timestamp}</td>
        `;
        tbody.appendChild(row);
    });
}

// Button event listeners
document.getElementById("latest-btn").addEventListener("click", () => {
    currentApi = API_LATEST;
    fetchSensorData();
});

document.getElementById("critical-btn").addEventListener("click", () => {
    currentApi = API_CRITICAL;
    fetchSensorData();
});

// Refresh every 5 seconds
setInterval(fetchSensorData, 5000);
fetchSensorData();
