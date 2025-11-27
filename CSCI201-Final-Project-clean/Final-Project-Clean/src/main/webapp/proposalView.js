document.addEventListener('DOMContentLoaded', () => {
  const urlParams = new URLSearchParams(window.location.search);
  const projectId = urlParams.get('projectId');

  if (!projectId) {
    alert('Missing project ID');
    window.location.href = 'index.html'; // redirect safely
    return;
  }

  console.log(`Loading proposals for projectId: ${projectId}`);

  fetch(`/api/project/${projectId}/proposals`)
    .then(response => {
      console.log('Response status:', response.status);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return response.json();
    })
    .then(data => {
      const header = document.getElementById('header-title');
      const container = document.getElementById('proposals-container');

      if (!header || !container) {
        console.error('Missing DOM elements: #header-title or #proposals-container');
        return;
      }

      header.innerText = `Proposals for Project #${projectId}`;
      if (!Array.isArray(data) || data.length === 0) {
        container.innerHTML = '<p>No proposals found.</p>';
        return;
      }

      container.innerHTML = '';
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
    .catch(err => {
      console.error('Failed to load proposals:', err);
      const container = document.getElementById('proposals-container');
      if (container) {
        container.innerHTML = '<p>Error loading proposals.</p>';
      }
    });
});
