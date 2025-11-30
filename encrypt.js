const CryptoJS = require("crypto-js");

const mode = process.argv[2];
const message = process.argv[3];
const secret = process.argv[4];

if (mode === "encrypt") {
    console.log(CryptoJS.AES.encrypt(message, secret+"").toString());
} else {
    const bytes = CryptoJS.AES.decrypt(message, secret+"");
    console.log(bytes.toString(CryptoJS.enc.Utf8));
}