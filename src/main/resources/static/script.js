const messagesContainer = document.querySelector('#messagesContainer');
const questionInput = document.querySelector('#questionInput');
const imageUpload = document.querySelector('#imageUpload')

async function sendQuestion(e) {
e.preventDefault();

const userMessageDiv = createUserMessage(questionInput.value.trim());
messagesContainer.appendChild(userMessageDiv);

try {
const imageUploadBase64 = imageFileToBase64(imageUpload.files[0]);
const response = await fetch('/askWithMemory', {
method: 'POST',
headers: {
'Content-Type': 'application/json'
},
body: JSON.stringify({ question: questionInput.value, image: imageUploadBase64})
});

if (!response.ok) throw new Error(`Ошибка сервера: ${response.status}`);

const dataStream = response.body.getReader();
let resultChunks = '';

while(true) {
const { done, value } = await dataStream.read();

if(done) break;

const decodedChunk = new TextDecoder("utf-8").decode(value);
resultChunks += decodedChunk;
}

const assistantMessageDiv = createAssistantMessage(resultChunks);
messagesContainer.appendChild(assistantMessageDiv);
} catch(error) {
console.error('Ошибка:', error.message);
alert('Что-то пошло не так.');
}

questionInput.value = ''; // Очистка поля ввода
}

function createUserMessage(text) {
const messageDiv = document.createElement('li');
messageDiv.className = 'user-message';
messageDiv.innerText = `Вы: ${text}`;
return messageDiv;
}

function createAssistantMessage(text) {
const messageDiv = document.createElement('li');
messageDiv.className = 'assistant-message';
messageDiv.innerText = `Ассистент: ${text}`;
return messageDiv;
}

function imageFileToBase64(file) {
    if(file) {
        var file = element.files[0];
          var reader = new FileReader();
          reader.onloadend = function() {
            console.log('RESULT', reader.result)
          }
          reader.imageFileToBase64(file);
  };
}