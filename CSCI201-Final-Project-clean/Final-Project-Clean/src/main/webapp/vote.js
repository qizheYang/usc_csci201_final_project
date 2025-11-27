document.addEventListener("DOMContentLoaded", () => {
    const userID = sessionStorage.getItem("userID");
    const planSelect = document.getElementById("planSelect");
    const proposalsContainer = document.getElementById("proposalsContainer");
    const messageBox = document.getElementById("message");

    if (!userID) {
        messageBox.textContent = "You must be logged in to vote.";
        return;
    }

    fetch(`/getTravelPlans?userID=${userID}`)
        .then(res => res.json())
        .then(data => {
            if (data.success && data.travelPlans.length > 0) {
                data.travelPlans.forEach(plan => {
                    const option = document.createElement("option");
                    option.value = plan.travelPlanID;
                    option.textContent = plan.planTitle;
                    planSelect.appendChild(option);
                });

                planSelect.disabled = false;
                planSelect.addEventListener("change", loadProposals);
            } else {
                messageBox.textContent = "No travel plans available.";
            }
        })
        .catch(err => {
            messageBox.textContent = "Error loading travel plans.";
            console.error(err);
        });

    function loadProposals() {
        const pollID = planSelect.value;
        proposalsContainer.innerHTML = "";
        if (!pollID) return;

        fetch(`/getProposals?pollID=${pollID}`)
            .then(res => res.json())
            .then(data => {
                if (data.success && data.proposals.length > 0) {
                    data.proposals.forEach(proposal => {
                        const div = document.createElement("div");
                        div.className = "proposal";

                        const title = document.createElement("h3");
                        title.textContent = proposal.title;

                        const desc = document.createElement("p");
                        desc.textContent = proposal.description;

                        const button = document.createElement("button");
                        button.textContent = "Vote";
                        button.onclick = () => submitVote(pollID, proposal.optionID);

                        div.appendChild(title);
                        div.appendChild(desc);
                        div.appendChild(button);
                        proposalsContainer.appendChild(div);
                    });
                } else {
                    messageBox.textContent = "No proposals found for this travel plan.";
                }
            })
            .catch(err => {
                messageBox.textContent = "Error loading proposals.";
                console.error(err);
            });
    }

    function submitVote(pollID, optionID) {
        fetch("/voteForProposal", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ pollID, optionID, userID })
        })
            .then(res => res.json())
            .then(data => {
                messageBox.textContent = data.message || "Vote submitted.";
            })
            .catch(err => {
                messageBox.textContent = "Error submitting vote.";
                console.error(err);
            });
    }
});
