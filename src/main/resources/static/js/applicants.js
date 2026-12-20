const approveButtons =
    document.querySelectorAll('.approve-button');

const rejectButtons =
    document.querySelectorAll('.reject-button');

// 참가 신청 승인
approveButtons.forEach(button => {

    button.addEventListener('click', async () => {

        if (!confirm('해당 신청자를 승인하시겠습니까?')) {
            return;
        }

        await processApplication(
            button,
            '참가 신청을 승인했습니다.'
        );
    });
});

// 참가 신청 거절
rejectButtons.forEach(button => {

    button.addEventListener('click', async () => {

        if (!confirm('해당 신청자를 거절하시겠습니까?')) {
            return;
        }

        await processApplication(
            button,
            '참가 신청을 거절했습니다.'
        );
    });
});

async function processApplication(button, successMessage) {

    const csrfToken =
        document.querySelector('meta[name="_csrf"]').content;
    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]').content;
    const buttons =
        button.closest('tr').querySelectorAll('button');

    buttons.forEach(btn => btn.disabled = true);

    try {
        const response = await fetch(button.dataset.url, {
            method: 'PATCH',
            headers: {
                [csrfHeader]: csrfToken
            }
        });

        if (response.redirected) {
            location.href = response.url;
            return;
        }

        if (!response.ok) {

            if (response.status === 403) {
                alert('접근 권한을 확인해 주세요.');
                return;
            }

            if (response.status === 404 ||
                response.status === 409) {

                const message = await response.text();

                alert(message);
                location.reload();
                return;
            }
            alert('요청 처리에 실패했습니다.');
            return;
        }
        alert(successMessage);
        location.reload();
    } catch (error) {
        alert('서버에 연결하지 못했습니다.');
    } finally {
        buttons.forEach(btn => btn.disabled = false);
    }
}