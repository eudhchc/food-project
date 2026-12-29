// 식사 기록 화면에서 음식 줄을 추가하고 뺀다
const items = document.getElementById('items');

// 줄을 빼면 번호가 비므로 items[0], items[1] ... 순서로 다시 매긴다
function renumber() {
    items.querySelectorAll('.item').forEach((row, index) => {
        row.querySelector('select').name = `items[${index}].foodId`;
        row.querySelector('input').name = `items[${index}].quantity`;
    });
}

// 고른 음식의 칼로리 × 먹은 양을 모두 더해 보여 준다
function updateTotal() {
    let total = 0;
    items.querySelectorAll('.item').forEach((row) => {
        const kcal = row.querySelector('select').selectedOptions[0]?.dataset.kcal ?? 0;
        total += Number(kcal) * Number(row.querySelector('input').value);
    });
    document.getElementById('total').textContent = Math.round(total).toLocaleString('ko-KR');
}

items.addEventListener('input', updateTotal);

document.getElementById('add-item').addEventListener('click', () => {
    const row = items.querySelector('.item').cloneNode(true);
    row.querySelector('select').value = '';
    row.querySelector('input').value = '1';
    row.querySelectorAll('.error').forEach((error) => error.remove());
    items.append(row);
    renumber();
    updateTotal();
    row.querySelector('select').focus();
});

items.addEventListener('click', (event) => {
    if (!event.target.classList.contains('remove')) return;
    if (items.querySelectorAll('.item').length === 1) return; // 마지막 한 줄은 남긴다
    event.target.closest('.item').remove();
    renumber();
    updateTotal();
});

updateTotal(); // 검증 오류로 다시 열린 화면에서도 합계를 맞춘다
