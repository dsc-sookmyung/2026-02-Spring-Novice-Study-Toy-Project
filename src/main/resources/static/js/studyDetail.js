const deleteButton = document.getElementById('delete-btn');

if (deleteButton) {
    deleteButton.addEventListener('click', async () => {
        const csrfToken = document.querySelector('meta[name="_csrf"]').content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;


        fetch(deleteButton.dataset.deleteUrl, {
            method: 'DELETE',
            headers: { [csrfHeader]: csrfToken }
        })
            .then(response => {
                if (response.status !== 204) {
                    alert('삭제에 실패했습니다.');
                    return;
                }

                alert('삭제가 완료되었습니다.');
                location.replace(deleteButton.dataset.listUrl);
            })
            .catch(() => {
                alert('서버에 연결하지 못했습니다.');
            })
    });
}

const applyButton = document.getElementById('apply-button');
const cancelButton = document.getElementById('cancel-button');
const applyDialog = document.getElementById('apply-dialog');

if (applyButton && applyDialog) {

    applyButton.addEventListener('click', () => {
        applyDialog.returnValue = '';
        applyDialog.showModal();
    });

    applyDialog.addEventListener('close', async () => {

        if (applyDialog.returnValue !== 'confirm') {
            return;
        }

        await sendApplicationRequest(
            applyButton,
            'POST',
            '참가 신청이 완료되었습니다.'
        );
    });
}

if (cancelButton) {

    cancelButton.addEventListener('click', async () => {

        if (!confirm('참가 신청을 취소하시겠습니까?')) {
            return;
        }

        await sendApplicationRequest(
            cancelButton,
            'DELETE',
            '참가 신청이 취소되었습니다.'
        );
    });
}

async function sendApplicationRequest(
    button,
    method,
    successMessage
) {
    const csrfToken =
        document.querySelector('meta[name="_csrf"]').content;

    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]').content;

    button.disabled = true;

    try {
        const response = await fetch(button.dataset.url, {
            method: method,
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
                alert('로그인 상태를 확인해 주세요.');
                return;
            }

            if (response.status === 404 ||
                response.status === 409) {

                const message = await response.text();
                alert(message);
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
        button.disabled = false;
    }
}