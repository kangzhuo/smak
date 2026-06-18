export function isPhone(phone) {
  return /^1[3-9]\d{9}$/.test(phone)
}

export function validatePassword(password) {
  return typeof password === 'string' && password.length >= 6 && password.length <= 32
}

export function requireSingleChineseCharacter(value) {
  return /^[一-龥]$/.test(value)
}
