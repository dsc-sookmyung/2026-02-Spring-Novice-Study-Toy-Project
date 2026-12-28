const filters = document.querySelectorAll('.tabs button');
const studyId = document.querySelector('.tabs').dataset.studyId;
const statusLabels = {
    PENDING: '대기',
    APPROVED: '승인',
    REJECTED: '거절',
    CANCELLED: '취소'
};
filters.forEach(filter => {
    filter.addEventListener('click', async () => {
        filters.forEach(button => {
            const selected = button === filter;
            button.classList.toggle('primary', selected);
            button.setAttribute('aria-pressed', String(selected));
        });

        await loadApplicants(filter);
    });
});

let currentController = null;
async function loadApplicants(filter) {
    currentController?.abort();
    const controller = new AbortController();
    currentController = controller;

    const status = filter.dataset.status;
    document.getElementById('applicant-list').closest('table')
        .classList.toggle('final-view', Boolean(filter.dataset.final));

    let url;
    if (filter.dataset.final) {
        url = `/api/studies/${studyId}/participants`;
    } else {
        url = `/api/studies/${studyId}/applications`;
        if(status) {
            url += `?status=${status}`;
        }
    }

    try {
        const response = await fetch(url, { signal: controller.signal });
        if (!response.ok) {
            const message = await response.text();
            const tbody = document.getElementById('applicant-list');
            tbody.innerHTML = '<tr><td colspan="5"></td></tr>';
            tbody.querySelector('td').textContent = message;
            return;
        }
        const applicants = await response.json();

        const tbody = document.getElementById('applicant-list');
        tbody.innerHTML = '';
        if (applicants.length === 0) {
            tbody.innerHTML = `
        <tr>
            <td colspan="5">해당하는 신청자가 없습니다.</td>
        </tr>
    `;
            return;
        }
        applicants.forEach((applicant, index) => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${index + 1}</td>
                <td class="applicant-name"></td>
                <td>${applicant.createdAt ? applicant.createdAt.replace('T', ' ').slice(0, 16) : '-'}</td>
                <td><span class="badge">${applicant.status ? statusLabels[applicant.status] ?? '알 수 없음' : (applicant.leader ? '스터디장' : '참여자')}</span></td>
                <td>${applicant.status === 'PENDING'
                    ? `<button type="button" class="primary approve-button"
                    data-url="/api/studies/${studyId}/applications/${applicant.applicationId}/approve">승인</button>
                    <button type="button" class="button reject-button"
                    data-url="/api/studies/${studyId}/applications/${applicant.applicationId}/reject">거절</button>`
                    : '-'}
                </td>
            `;
            row.querySelector('.applicant-name').textContent = applicant.name;
            tbody.appendChild(row);
        });
    }
    catch (error) {
        // 새로운 요청으로 인해 취소된 경우는 서버 오류로 처리하지 않음
        if (error.name === 'AbortError') return;

        document.getElementById('applicant-list').innerHTML = `
            <tr>
                <td colspan="5">서버에 연결하지 못했습니다.</td>
            </tr>
        `;
    }

}

document.getElementById('applicant-list').addEventListener('click', async (event) => {

    // 참가 신청 승인
    const approveButton = event.target.closest('.approve-button');
    if (approveButton) {
        if (!confirm('해당 신청자를 승인하시겠습니까?')) {
            return;
        }
        await processApplication(approveButton, '참가 신청을 승인했습니다.');
        return;
    }
    // 참가 신청 거절
    const rejectedButton = event.target.closest('.reject-button');
    if (rejectedButton) {
        if (!confirm('해당 신청자를 거절하시겠습니까?')) {
            return;
        }
        await processApplication(rejectedButton, '참가 신청을 거절했습니다.');
        return;
    }


});

async function refreshCurrentApplicants() {
    const selectedFitler = document.querySelector('.tabs button[aria-pressed="true"]');

    if (selectedFitler) {
        await loadApplicants(selectedFitler);
    }
}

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
                await refreshCurrentApplicants();
                return;
            }
            alert('요청 처리에 실패했습니다.');
            return;
        }
        alert(successMessage);
        await refreshCurrentApplicants();

    } catch (error) {
        alert('서버에 연결하지 못했습니다.');
    } finally {
        buttons.forEach(btn => btn.disabled = false);
    }
}