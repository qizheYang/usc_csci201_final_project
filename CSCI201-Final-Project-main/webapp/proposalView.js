window.onload = () => {
    const urlParams = new URLSearchParams(window.location.search);
    const projectId = urlParams.get('projectId');
  
    if (!projectId) {
      alert('Missing project ID');
      return;
    }
  
    fetch(`/api/project/${projectId}/proposals`)
      .then(response => response.json())
      .then(data => {
        document.getElementById('header-title').innerText = `Proposals for Project #${projectId}`;
        const container = document.getElementById('proposals-container');
  
        if (data.length === 0) {
          container.innerHTML = '<p>No proposals found.</p>';
          return;
        }
  
        data.forEach(proposal => {
          const div = document.createElement('div');
          div.className = 'proposal-card';
          div.innerHTML = `
            <h3>${proposal.title}</h3>
            <p><strong>Location:</strong> ${proposal.location}</p>
            <p><strong>Start:</strong> ${proposal.startDate}</p>
            <p><strong>End:</strong> ${proposal.endDate}</p>
            <p><strong>Activities:</strong> ${proposal.activityList?.join(', ') || 'N/A'}</p>
            <p><strong>Cost:</strong> $${proposal.costEstimate}</p>
          `;
          container.appendChild(div);
        });
      })
      .catch(err => console.error('Failed to load proposals:', err));
  };
  