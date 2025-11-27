window.onload = () => {
    loadProjects('/api/projects/personal', 'personal-projects');
    loadProjects('/api/projects/shared', 'shared-projects');
  };
  
  function loadProjects(endpoint, containerId) {
    fetch(endpoint)
      .then(response => response.json())
      .then(data => {
        const container = document.getElementById(containerId);
        if (data.length === 0) {
          container.innerHTML = '<p>No projects found.</p>';
          return;
        }
  
        data.forEach(project => {
          const card = document.createElement('div');
          card.className = 'card';
          card.innerHTML = `
            <h3>${project.name}</h3>
            <button onclick="viewProposals(${project.projectID})">View Proposals</button>
          `;
          container.appendChild(card);
        });
      })
      .catch(err => console.error('Failed to load projects:', err));
  }
  
  function viewProposals(projectId) {
    window.location.href = `proposalView.html?projectId=${projectId}`;
  }
  