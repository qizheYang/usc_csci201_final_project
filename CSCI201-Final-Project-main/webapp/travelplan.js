document.addEventListener('DOMContentLoaded', function() {
    if (window.location.pathname.includes('EditTravelPlan.html')) {
		const travelPlanId = new URLSearchParams(window.location.search).get('id');
        
        if (travelPlanId) {
            document.getElementById('travelPlanId').value = travelPlanId;
            loadTravelPlanData(travelPlanId);
        } 
        else {
            alert('No travel plan ID provided');
            window.location.href = '/CSCI201-Final-Project/travelplan.html';
        }
    }
});

function loadTravelPlanData(travelPlanId) {
    console.log("loadTravelPlanData function start");

    const formElements = document.getElementById('editTravelPlanForm').elements;
    for (let i = 0; i < formElements.length; i++) {
        if (formElements[i].type !== 'hidden') {
            formElements[i].disabled = true;
        }
    }
    
    const url = `/CSCI201-Final-Project/editTravelPlan?travelPlanId=${travelPlanId}`;
    fetch(url, { method: 'GET' })
        .then(response => {
            return response.json();
        })
        .then(result => {
            if (result.success) {
                console.log("Load travel plan success");
				
                document.getElementById('planTitle').value = result.planTitle;
                document.getElementById('planDescription').value = result.planDescription;
                document.getElementById('finalizedStatus').checked = result.finalizedStatus;
				
                if (result.location) {
                    document.getElementById('location').value = result.location;
                }
                if (result.costEstimate) {
                    document.getElementById('costEstimate').value = result.costEstimate;
                }
                
                for (let i = 0; i < formElements.length; i++) {
                    if (formElements[i].type !== 'hidden') {
                        formElements[i].disabled = false;
                    }
                }
                
                if (document.getElementById('comments-container')) {
                    loadComments(travelPlanId);
                }
            } 
            else {
                console.log("Load travel plan failed");
                alert('Failed to load travel plan: ' + result.message);
                window.location.href = '/CSCI201-Final-Project/travelplan.html';
            }
        })
        .catch(error => {
            console.error('loadTravelPlanData error: ', error);
            alert('An error occurred while loading the travel plan');
            window.location.href = '/CSCI201-Final-Project/travelplan.html';
        });
}

function deleteTravelPlan() {
    const travelPlanId = new URLSearchParams(window.location.search).get('id');
    if (!travelPlanId) {
        alert('Error: Travel plan ID not found');
        return;
    }
    
    if (confirm('Delete Travel Plan?')) {
        const deleteButton = document.getElementById('deleteButton');
        const originalText = deleteButton.textContent;
        deleteButton.disabled = true;
        
        const url = "/CSCI201-Final-Project/deleteTravelPlan";
        var jsonData = {"travelPlanId": travelPlanId};
        
        fetch(url, {
            method: 'POST', 
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(jsonData)
        })
        .then(response => {
            return response.json();
        })
        .then(result => {
            if (result.success) {
                console.log("Delete travel plan success");
                alert('Travel plan deleted successfully');
                window.location.href = '/CSCI201-Final-Project/travelplan.html';
            } 
            else {
                console.log("Delete travel plan failed");
                console.log(result);
                alert('Failed to delete travel plan: ' + result.message);
                deleteButton.disabled = false;
                deleteButton.textContent = originalText;
            }
        })
        .catch(error => {
            console.error('deleteTravelPlan error: ', error);
            alert('An error occurred while deleting the travel plan');
            deleteButton.disabled = false;
            deleteButton.textContent = originalText;
        });
    }
}

function updateTravelPlan() {
	const travelPlanId = new URLSearchParams(window.location.search).get('id');
            
    const planTitle = document.getElementById('planTitle').value.trim();
    const planDescription = document.getElementById('planDescription').value.trim();
    const finalizedStatus = document.getElementById('finalizedStatus').checked;
    const location = document.getElementById('location').value.trim();
    const costEstimate = document.getElementById('costEstimate').value;

    if (!travelPlanId) {
        alert('Error: Travel plan ID not found');
        return;
    }
    
    if (!planTitle) {
        document.getElementById('validation-message-title').style.display = 'block';
        return;
    } else {
        document.getElementById('validation-message-title').style.display = 'none';
    }

    const saveButton = document.getElementById('saveButton');
    const originalText = saveButton.textContent;
    saveButton.disabled = true;

    const url = "/CSCI201-Final-Project/editTravelPlan";
    var jsonData = {
        "travelPlanId": travelPlanId,
        "planTitle": planTitle,
        "planDescription": planDescription,
        "finalizedStatus": finalizedStatus,
        "location": location,
        "costEstimate": costEstimate
    };
    
    fetch(url, {
        method: 'POST', 
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(jsonData)
    })
    .then(response => {
        return response.json();
    })
    .then(result => {
        if (result.success) {
            console.log("Update travel plan success");
            alert('Travel plan updated successfully');
            if (finalizedStatus) {
			const url = `/CSCI201-Final-Project/editTravelPlan?travelPlanId=${travelPlanId}`;
                window.location.href = url;
            } else {
                loadTravelPlanData(travelPlanId);
                saveButton.disabled = false;
                saveButton.textContent = originalText;
            }
        } 
        else {
            console.log("Update travel plan failed");
            alert('Failed to update travel plan: ' + result.message);
            saveButton.disabled = false;
            saveButton.textContent = originalText;
        }
    })
    .catch(error => {
        console.error('updateTravelPlan error: ', error);
		alert('Failed to update travel plan: ' + result.message);
        saveButton.disabled = false;
        saveButton.textContent = originalText;
    });
}

function createTravelPlan() {
	const username = localStorage.getItem("username");

    const groupID = document.getElementById('groupID').value;
    const planTitle = document.getElementById('planTitle').value.trim();
    const planDescription = document.getElementById('planDescription').value.trim();
    const location = document.getElementById('location').value.trim();
    const costEstimate = document.getElementById('costEstimate').value;
    
    if (!planTitle) {
        document.getElementById('validation-message-title').style.display = 'block';
        return;
    } else {
        document.getElementById('validation-message-title').style.display = 'none';
    }
    
    const saveButton = document.getElementById('saveButton');
    const originalText = saveButton.textContent;
    saveButton.disabled = true;
    
    const url = "/CSCI201-Final-Project/createTravelPlan";
    var jsonData = {
        "groupID": groupID,
        "planTitle": planTitle,
        "planDescription": planDescription,
        "location": location,
        "costEstimate": costEstimate,
		"username": username
    };
    
    fetch(url, {
        method: 'POST', 
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(jsonData)
    })
    .then(response => {
        return response.json();
    })
    .then(result => {
        if (result.success) {
            console.log("Create travel plan success");
            alert('Travel plan created successfully');
            window.location.href = '/CSCI201-Final-Project/travelplan.html';
        }
        else {
            console.log("Create travel plan failed");
            alert('Failed to create travel plan: ' + result.message);
            saveButton.disabled = false;
            saveButton.textContent = originalText;
        }
    })
    .catch(error => {
        console.error('createTravelPlan error: ', error);
		alert('Failed to create travel plan: ' + result.message);
        saveButton.disabled = false;
        saveButton.textContent = originalText;
    });
}

function goBackToList() {
    window.location.href = '/CSCI201-Final-Project/travelplan.html';
}