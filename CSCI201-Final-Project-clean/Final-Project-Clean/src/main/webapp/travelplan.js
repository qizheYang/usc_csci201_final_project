document.addEventListener('DOMContentLoaded', async () => {
  const urlParams = new URLSearchParams(window.location.search);
  const travelPlanId = urlParams.get('id');

  if (travelPlanId && window.location.pathname.includes('editTravelPlan.html')) {
    await loadTravelPlan(travelPlanId);
  }
});

async function loadTravelPlan(travelPlanId) {
  try {
    const response = await fetch(`editTravelPlan?travelPlanId=${travelPlanId}`);
    const result = await response.json();

    if (!result.success) throw new Error(result.message || 'Unknown error');

    document.getElementById('travelPlanId').value = result.travelPlanID;
    document.getElementById('planTitle').value = result.planTitle;
    document.getElementById('planDescription').value = result.planDescription;
    document.getElementById('location').value = result.location || '';
    document.getElementById('costEstimate').value = result.costEstimate || 0;
    document.getElementById('finalizedStatus').checked = result.finalizedStatus;

    const username = localStorage.getItem('username');
    const currentUserId = await getUserId(username);
    document.getElementById('currentUserId').value = currentUserId;
    document.getElementById('planOwnerId').value = result.ownerID;
    document.getElementById('createdBy').value = result.ownerUsername || 'Unknown';
    document.getElementById('dateCreated').value = result.dateCreated || '';

    const isOwner = currentUserId == result.ownerID;

    if (!isOwner) {
      document.getElementById('page-title').textContent = 'View Travel Plan';
      disableForm();
    } else {
      document.getElementById('page-title').textContent = 'Edit Travel Plan';
    }
  } catch (error) {
    alert('Error loading travel plan');
    window.location.href = 'allProposals.html';
  }
}

function disableForm() {
  document.getElementById('planTitle').readOnly = true;
  document.getElementById('planDescription').readOnly = true;
  document.getElementById('location').readOnly = true;
  document.getElementById('costEstimate').readOnly = true;
  document.getElementById('finalizedStatus').disabled = true;

  document.getElementById('finalized-section').style.display = 'none';
  document.getElementById('deleteButton').style.display = 'none';
  document.getElementById('saveButton').style.display = 'none';
  document.getElementById('cancelButton').textContent = 'Back to List';
}

async function getUserId(username) {
  try {
    const response = await fetch(`getUserId?username=${encodeURIComponent(username)}`);
    const data = await response.json();
    return data.success ? data.userId : null;
  } catch (error) {
    return null;
  }
}

function createTravelPlan() {
  const username = document.getElementById("username").value;
  const groupID = parseInt(document.getElementById("groupID").value);
  const planTitle = document.getElementById("planTitle").value.trim();
  const planDescription = document.getElementById("planDescription").value.trim();
  const location = document.getElementById("location").value.trim();
  const costEstimate = document.getElementById("costEstimate").value;

  if (!username) {
    alert("You must be logged in to create a travel plan.");
    return;
  }

  if (!planTitle) {
    document.getElementById('validation-message-title').style.display = 'block';
    return;
  }
  document.getElementById('validation-message-title').style.display = 'none';

  const saveButton = document.getElementById('saveButton');
  const originalText = saveButton.textContent;
  saveButton.disabled = true;

  fetch('createTravelPlan', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username,
      groupID,
      planTitle,
      planDescription,
      location,
      costEstimate
    })
  })
    .then(res => res.json())
    .then(result => {
      if (result.success) {
        alert('Travel plan created successfully');
        window.location.href = 'allProposals.html';
      } else {
        throw new Error(result.message || 'Creation failed');
      }
    })
    .catch(error => {
      alert('Failed to create travel plan: ' + error.message);
      saveButton.disabled = false;
      saveButton.textContent = originalText;
    });
}

function updateTravelPlan() {
  const travelPlanId = new URLSearchParams(window.location.search).get('id');
  const planTitle = document.getElementById('planTitle').value.trim();
  const planDescription = document.getElementById('planDescription').value.trim();
  const finalizedStatus = document.getElementById('finalizedStatus').checked;
  const location = document.getElementById('location').value.trim();
  const costEstimate = document.getElementById('costEstimate').value;

  if (!planTitle) {
    document.getElementById('validation-message-title').style.display = 'block';
    return;
  }
  document.getElementById('validation-message-title').style.display = 'none';

  const saveButton = document.getElementById('saveButton');
  const originalText = saveButton.textContent;
  saveButton.disabled = true;

  fetch('editTravelPlan', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      travelPlanId,
      planTitle,
      planDescription,
      finalizedStatus,
      location,
      costEstimate
    })
  })
    .then(res => res.json())
    .then(result => {
      if (result.success) {
        alert('Travel plan updated successfully');
        window.location.href = `editTravelPlan.html?id=${travelPlanId}`;
      } else {
        throw new Error(result.message || 'Update failed');
      }
    })
    .catch(error => {
      alert('Failed to update: ' + error.message);
      saveButton.disabled = false;
      saveButton.textContent = originalText;
    });
}

function deleteTravelPlan() {
  const travelPlanId = new URLSearchParams(window.location.search).get('id');
  if (!confirm('Delete Travel Plan?')) return;

  const deleteButton = document.getElementById('deleteButton');
  deleteButton.disabled = true;

  fetch('/deleteTravelPlan', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ travelPlanId })
  })
    .then(res => res.json())
    .then(result => {
      if (result.success) {
        alert('Travel plan deleted.');
        window.location.href = 'allProposals.html';
      } else {
        throw new Error(result.message || 'Delete failed');
      }
    })
    .catch(error => {
      alert('Failed to delete: ' + error.message);
      deleteButton.disabled = false;
    });
}

function goBackToList() {
  window.location.href = 'allProposals.html';
}

async function searchFlights() {
    const from = document.getElementById('flightFrom').value;
    const to = document.getElementById('flightTo').value;
    const date = document.getElementById('flightDate').value;
    const flightResultsDiv = document.getElementById('flightResults');
    flightResultsDiv.innerHTML = 'Searching for flights...';

    try {
        const url = `/api/flights?from=${encodeURIComponent(from)}&to=${encodeURIComponent(to)}&date=${encodeURIComponent(date)}`;
        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        const flights = await response.json();

        if (flights.length === 0) {
            flightResultsDiv.innerHTML = 'No flights found.';
        } else {
            let resultsHTML = '';
            flights.forEach(flight => {
                resultsHTML += `
                    <div class="border p-2 mb-2">
                        <p><strong>Airline:</strong> ${flight.airline}</p>
                        <p><strong>Departure:</strong> ${flight.departure}</p>
                        <p><strong>Arrival:</strong> ${flight.arrival}</p>
                        <p><strong>Duration:</strong> ${flight.duration}</p>
                        <p><strong>Stops:</strong> ${flight.stops}</p>
                        <p><strong>Flight Number:</strong> ${flight.flightNumber}</p>
                        <p><strong>Price:</strong> USD ${flight.price}</p>
                        <p><strong>Legs:</strong></p>
                        <ul>
                            ${flight.legs.map(leg => `<li>${leg}</li>`).join('')}
                        </ul>
                    </div>
                `;
            });
            flightResultsDiv.innerHTML = resultsHTML;
        }

    } catch (error) {
        console.error('Error fetching flights:', error);
        flightResultsDiv.innerHTML = 'Failed to fetch flights.';
    }
}

async function searchWeather() {
  const location = document.getElementById('weatherLocation').value.trim();
  const weatherResultsDiv = document.getElementById('weatherResults');
  weatherResultsDiv.innerHTML = 'Searching...';

  if (!location) {
    weatherResultsDiv.innerHTML = '<div class="text-danger">Please enter a location.</div>';
    return;
  }

  try {
    const url = `api/weather?location=${encodeURIComponent(location)}`;
    const response = await fetch(url);

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }

    const weatherData = await response.json();
    let iconHTML = '';
    if (weatherData.iconUrl) {
      iconHTML = `<img src="${weatherData.iconUrl}" alt="Weather Icon" />`;
    }
    weatherResultsDiv.innerHTML = `
      <p><strong>Temperature:</strong> ${weatherData.temperature}°C</p>
      <p><strong>Condition:</strong> ${weatherData.condition}</p>
      ${iconHTML}
    `;
    const locationInput = document.getElementById('location');
    if (!locationInput.value.trim()) {
      locationInput.value = location;
    }

  } catch (error) {
    weatherResultsDiv.innerHTML = `<div class="text-danger">Failed to fetch weather: ${error.message}</div>`;
    console.error(error);
  }
}

document.addEventListener('DOMContentLoaded', async () => {
  const cityInput = document.getElementById('hotelLocation');
  const checkInInput = document.getElementById('checkInDate');
  const checkOutInput = document.getElementById('checkOutDate');

  // Default to today and tomorrow
  const today = new Date();
  const tomorrow = new Date();
  tomorrow.setDate(today.getDate() + 1);

  checkInInput.value = today.toISOString().split('T')[0];
  checkOutInput.value = tomorrow.toISOString().split('T')[0];
});

async function searchHotels() {
  const city = document.getElementById('hotelLocation').value.trim();
  const checkInDate = document.getElementById('checkInDate').value;
  const checkOutDate = document.getElementById('checkOutDate').value;
  const hotelResultsDiv = document.getElementById('hotelResults');
  hotelResultsDiv.innerHTML = 'Searching hotels...';

  if (!city || !checkInDate || !checkOutDate) {
    hotelResultsDiv.innerHTML = '<div class="text-danger">Please enter all fields: city, check-in date, and check-out date.</div>';
    return;
  }

  try {
    const url = `api/hotels?city=${encodeURIComponent(city)}&checkInDate=${encodeURIComponent(checkInDate)}&checkOutDate=${encodeURIComponent(checkOutDate)}`;
    const response = await fetch(url);

    if (!response.ok) throw new Error(`HTTP error! Status: ${response.status}`);

    const hotels = await response.json();
    if (hotels.length === 0) {
      hotelResultsDiv.innerHTML = '<div>No hotels found.</div>';
      return;
    }

    let resultsHTML = '';
    hotels.forEach(hotel => {
      resultsHTML += `
        <div class="border p-2 mb-2">
          <p><strong>Hotel Name:</strong> ${hotel.hotelName}</p>
          <p><strong>Lowest Room Rate:</strong> $${hotel.lowestRoomRate}</p>
          <p><strong>Distance from Airport:</strong> ${hotel.distanceFromAirport} km</p>
          <p><strong>Check-In Date:</strong> ${hotel.checkInDate}</p>
          <p><strong>Check-Out Date:</strong> ${hotel.checkOutDate}</p>
          <p><strong>Address:</strong> ${hotel.formattedAddress}</p>
          <p><strong>Latitude:</strong> ${hotel.latitude}</p>
          <p><strong>Longitude:</strong> ${hotel.longitude}</p>
        </div>`;
    });
    hotelResultsDiv.innerHTML = resultsHTML;

  } catch (error) {
    console.error('Error fetching hotels:', error);
    hotelResultsDiv.innerHTML = `<div class="text-danger">Failed to fetch hotels: ${error.message}</div>`;
  }
}
