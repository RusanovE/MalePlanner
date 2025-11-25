function showNotification(message, type = 'success') {
	const existing = document.querySelector('.notification');
	if (existing) {
		existing.remove();
	}

	const notification = document.createElement('div');
	notification.className = `notification notification-${type}`;
	notification.textContent = message;
	document.body.appendChild(notification);

	setTimeout(() => {
		notification.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
		notification.style.opacity = '0';
		notification.style.transform = 'translateX(100%)';
		setTimeout(() => notification.remove(), 300);
	}, 3000);
}

