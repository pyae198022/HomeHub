// ---------- 1. RENT / SALE ----------
const price = document.getElementById('price');
const priceLabel = document.getElementById('priceLabel');
const priceHint = document.getElementById('priceHint');
const listingTypes = document.querySelectorAll('input[name="listingType"]');
const rentFields = document.querySelectorAll('.rent-only');

function updateForm() {
  const isRent = document.querySelector('input[value="RENT"]').checked;

  // Deposit, lease and date are only for RENT
  rentFields.forEach(field => field.hidden = !isRent);
  priceLabel.textContent = isRent ? 'Monthly rent (MMK)' : 'Sale price (MMK)';

  // 1 lakh = 100,000
  const lakhs = price.value / 100000;
  priceHint.textContent = lakhs > 0 ? '= ' + lakhs.toLocaleString('en-US') + ' lakhs' : '';
}

listingTypes.forEach(type => type.addEventListener('change', updateForm));
price.addEventListener('input', updateForm);
updateForm();

// ---------- 2. Photos ----------
const MAX_PHOTOS = 10;
const MAX_SIZE = 5 * 1024 * 1024; // 5 MB

const photoInput = document.getElementById('photos');
const photoList = document.getElementById('photoList');
const addPhotoBox = document.getElementById('addPhoto');
const photoCount = document.getElementById('photoCount');
const photoError = document.getElementById('photoError');
let photos = []; // photos chosen so far

photoInput.addEventListener('change', () => {
  photoError.textContent = '';

  for (const file of photoInput.files) {
    const error = checkPhoto(file);
    if (error) {
      photoError.textContent = error;
    } else {
      photos.push(file);
    }
  }
  showPhotos();
});

function checkPhoto(file) {
  if (file.type !== 'image/jpeg' && file.type !== 'image/png') return 'Only JPG or PNG photos are allowed';
  if (file.size > MAX_SIZE) return file.name + ' is larger than 5 MB';
  if (photos.length >= MAX_PHOTOS) return 'You can upload up to 10 photos';
  return '';
}

function showPhotos() {
  // Put the chosen photos back in the input so the form sends all of them
  const data = new DataTransfer();
  photos.forEach(file => data.items.add(file));
  photoInput.files = data.files;

  // Draw the photo boxes again
  document.querySelectorAll('.photo').forEach(box => box.remove());
  photos.forEach((file, index) => photoList.insertBefore(createPhotoBox(file, index), addPhotoBox));

  photoCount.textContent = photos.length + ' of ' + MAX_PHOTOS + ' selected';
  addPhotoBox.hidden = photos.length >= MAX_PHOTOS;
}

function createPhotoBox(file, index) {
  const box = document.createElement('div');
  box.className = 'photo';

  const image = document.createElement('img');
  image.src = URL.createObjectURL(file);
  image.alt = file.name;
  box.append(image);

  if (index === 0) {
    const cover = document.createElement('span');
    cover.className = 'cover';
    cover.textContent = 'Cover';
    box.append(cover);
  }

  const removeButton = document.createElement('button');
  removeButton.type = 'button';
  removeButton.textContent = '×';
  removeButton.setAttribute('aria-label', 'Remove ' + file.name);
  removeButton.addEventListener('click', () => {
    photos.splice(index, 1);
    showPhotos();
  });
  box.append(removeButton);

  return box;
}
