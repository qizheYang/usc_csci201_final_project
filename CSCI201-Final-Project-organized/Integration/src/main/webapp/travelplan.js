async function getUserId(username) {
    try {
        const response = await fetch(`/CSCI201-Final-Project/getUserId?username=${encodeURIComponent(username)}`);
        const data = await response.json();
        if (data.success) {
            return data.userId;
        }
        return null;
    } catch (error) {
        console.error("getUserId error:", error);
        return null;
    }
}

async function loadTravelPlan() {
    const urlParams = new URLSearchParams(window.location.search);
    const travelPlanId = urlParams.get('id');
    
    if (!travelPlanId) {
        alert('No travel plan ID provided');
        window.location.href = 'AllProposals.html';
        return;
    }

    try {
        const response = await fetch(`/CSCI201-Final-Project/editTravelPlan?travelPlanId=${travelPlanId}`);
        const result = await response.json();
        
        if (result.success) {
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
                
                document.getElementById('planTitle').readOnly = true;
                document.getElementById('planDescription').readOnly = true;
                document.getElementById('location').readOnly = true;
                document.getElementById('costEstimate').readOnly = true;
                document.getElementById('finalizedStatus').disabled = true;
                
                document.getElementById('finalized-section').style.display = 'none';
                document.getElementById('deleteButton').style.display = 'none';
                document.getElementById('saveButton').style.display = 'none';
                document.getElementById('cancelButton').textContent = 'Back to List';
            } else {
                document.getElementById('page-title').textContent = 'Edit Travel Plan';
            }
        } else {
            alert('Failed to load travel plan: ' + (result.message || 'Unknown error'));
            window.location.href = 'AllProposals.html';
        }
    } catch (error) {
        console.error('Error loading travel plan:', error);
        alert('An error occurred while loading the travel plan');
        window.location.href = 'AllProposals.html';
    }
}