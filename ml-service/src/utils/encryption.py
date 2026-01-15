import hashlib
import secrets
from typing import Union, Tuple
from cryptography.fernet import Fernet
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.primitives.kdf.pbkdf2 import PBKDF2HMAC
import base64
import os


def generate_key() -> bytes:
    """Generate a random key for encryption/decryption.
    
    Returns:
        Randomly generated key as bytes
    """
    return Fernet.generate_key()


def create_fernet_instance(key: Union[bytes, str]) -> Fernet:
    """Create a Fernet instance with the given key.
    
    Args:
        key: Encryption key as bytes or base64-encoded string
        
    Returns:
        Fernet instance for encryption/decryption
    """
    if isinstance(key, str):
        key = key.encode('utf-8')
    
    return Fernet(key)


def encrypt_data(data: Union[str, bytes], key: Union[bytes, str]) -> bytes:
    """Encrypt data using Fernet symmetric encryption.
    
    Args:
        data: Data to encrypt (string or bytes)
        key: Encryption key
        
    Returns:
        Encrypted data as bytes
    """
    if isinstance(data, str):
        data = data.encode('utf-8')
    
    fernet = create_fernet_instance(key)
    encrypted_data = fernet.encrypt(data)
    
    return encrypted_data


def decrypt_data(encrypted_data: Union[str, bytes], key: Union[bytes, str]) -> str:
    """Decrypt data using Fernet symmetric encryption.
    
    Args:
        encrypted_data: Data to decrypt (string or bytes)
        key: Decryption key
        
    Returns:
        Decrypted data as string
    """
    if isinstance(encrypted_data, str):
        encrypted_data = encrypted_data.encode('utf-8')
    
    fernet = create_fernet_instance(key)
    decrypted_data = fernet.decrypt(encrypted_data)
    
    return decrypted_data.decode('utf-8')


def hash_password(password: str, salt: bytes = None) -> Tuple[bytes, bytes]:
    """Hash a password using PBKDF2 with SHA256.
    
    Args:
        password: Password to hash
        salt: Salt for hashing. If None, a random salt is generated.
        
    Returns:
        Tuple of (hashed_password, salt) as bytes
    """
    if salt is None:
        salt = os.urandom(16)  # Generate a random 16-byte salt
    
    # Create a PBKDF2 instance
    kdf = PBKDF2HMAC(
        algorithm=hashes.SHA256(),
        length=32,  # 32 bytes = 256 bits
        salt=salt,
        iterations=100000,  # Recommended iteration count for PBKDF2
    )
    
    # Hash the password
    hashed_password = kdf.derive(password.encode('utf-8'))
    
    return hashed_password, salt


def verify_password(password: str, hashed_password: bytes, salt: bytes) -> bool:
    """Verify a password against its hash.
    
    Args:
        password: Password to verify
        hashed_password: Previously computed hash
        salt: Salt used for hashing
        
    Returns:
        True if password matches the hash, False otherwise
    """
    try:
        kdf = PBKDF2HMAC(
            algorithm=hashes.SHA256(),
            length=32,
            salt=salt,
            iterations=100000,
        )
        kdf.verify(password.encode('utf-8'), hashed_password)
        return True
    except Exception:
        return False


def generate_salt(length: int = 16) -> bytes:
    """Generate a cryptographically secure random salt.
    
    Args:
        length: Length of the salt in bytes
        
    Returns:
        Random salt as bytes
    """
    return os.urandom(length)


def hash_data(data: Union[str, bytes], algorithm: str = 'sha256') -> str:
    """Hash arbitrary data using the specified algorithm.
    
    Args:
        data: Data to hash (string or bytes)
        algorithm: Hash algorithm to use ('sha256', 'sha512', 'md5')
        
    Returns:
        Hex representation of the hash
    """
    if isinstance(data, str):
        data = data.encode('utf-8')
    
    if algorithm.lower() == 'sha256':
        hasher = hashlib.sha256()
    elif algorithm.lower() == 'sha512':
        hasher = hashlib.sha512()
    elif algorithm.lower() == 'md5':
        hasher = hashlib.md5()
    else:
        raise ValueError(f"Unsupported hash algorithm: {algorithm}")
    
    hasher.update(data)
    return hasher.hexdigest()


def create_secure_token(length: int = 32) -> str:
    """Create a cryptographically secure random token.
    
    Args:
        length: Length of the token in bytes (default 32 bytes = 256 bits)
        
    Returns:
        Secure random token as hex string
    """
    return secrets.token_hex(length)


def derive_key_from_password(password: str, salt: bytes, iterations: int = 100000) -> bytes:
    """Derive a cryptographic key from a password using PBKDF2.
    
    Args:
        password: Password to derive key from
        salt: Salt for key derivation
        iterations: Number of PBKDF2 iterations
        
    Returns:
        Derived key as bytes
    """
    kdf = PBKDF2HMAC(
        algorithm=hashes.SHA256(),
        length=32,  # 32 bytes = 256 bits
        salt=salt,
        iterations=iterations,
    )
    
    key = kdf.derive(password.encode('utf-8'))
    return key


def encrypt_with_password(data: Union[str, bytes], password: str) -> Tuple[bytes, bytes]:
    """Encrypt data using a password-derived key.
    
    Args:
        data: Data to encrypt
        password: Password to use for encryption
        
    Returns:
        Tuple of (encrypted_data, salt) as bytes
    """
    if isinstance(data, str):
        data = data.encode('utf-8')
    
    # Generate a random salt
    salt = generate_salt()
    
    # Derive a key from the password
    key = derive_key_from_password(password, salt)
    
    # Encode the key for Fernet (requires base64 encoding)
    encoded_key = base64.urlsafe_b64encode(key)
    
    # Encrypt the data
    fernet = Fernet(encoded_key)
    encrypted_data = fernet.encrypt(data)
    
    return encrypted_data, salt


def decrypt_with_password(encrypted_data: Union[str, bytes], password: str, salt: bytes) -> str:
    """Decrypt data using a password-derived key.
    
    Args:
        encrypted_data: Data to decrypt
        password: Password to use for decryption
        salt: Salt used during encryption
        
    Returns:
        Decrypted data as string
    """
    if isinstance(encrypted_data, str):
        encrypted_data = encrypted_data.encode('utf-8')
    
    # Derive the key from the password and salt
    key = derive_key_from_password(password, salt)
    
    # Encode the key for Fernet (requires base64 encoding)
    encoded_key = base64.urlsafe_b64encode(key)
    
    # Decrypt the data
    fernet = Fernet(encoded_key)
    decrypted_data = fernet.decrypt(encrypted_data)
    
    return decrypted_data.decode('utf-8')


def generate_api_key() -> str:
    """Generate a secure API key.
    
    Returns:
        Secure API key as string
    """
    # Generate a 32-byte random token and encode it in a URL-safe format
    api_key = secrets.token_urlsafe(32)
    return api_key


def validate_api_key(api_key: str) -> bool:
    """Validate the format of an API key.
    
    Args:
        api_key: API key to validate
        
    Returns:
        True if valid format, False otherwise
    """
    # Check if the API key is a valid URL-safe base64 string
    try:
        # Decode the API key to check if it's valid base64
        decoded = base64.urlsafe_b64decode(api_key + '=' * (4 - len(api_key) % 4))
        # Check if it's the right length (should be 32 bytes originally)
        return len(decoded) >= 32
    except Exception:
        return False