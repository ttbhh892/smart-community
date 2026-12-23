import requests
import base64
import json
from Crypto.Cipher import AES

# AES 配置（和 Java 保持一致）
AES_KEY = "H4NB+2ZaSdsg/kV7iVCVv6MRrMJK9tbwkhRs4iuKpxM="  # Base64 编码的 key
AES_IV = "wv1/a+4PmyTGsK4X"  # Base64 编码的 IV
GCM_TAG_LENGTH = 16  # GCM 标签长度 (字节)


def aes_encrypt(plain_text: str) -> str:
    """
    AES/GCM/NoPadding 加密
    返回 Base64 编码的密文（密文 + tag）
    """
    key = base64.b64decode(AES_KEY)
    iv = base64.b64decode(AES_IV)

    cipher = AES.new(key, AES.MODE_GCM, nonce=iv, mac_len=GCM_TAG_LENGTH)
    ciphertext, tag = cipher.encrypt_and_digest(plain_text.encode("utf-8"))

    # Java 默认拼接 ciphertext + tag
    final_bytes = ciphertext + tag
    return base64.b64encode(final_bytes).decode("utf-8")


def aes_decrypt(cipher_text_b64: str) -> str:
    """
    AES/GCM/NoPadding 解密
    输入 Base64 编码的密文
    """
    key = base64.b64decode(AES_KEY)
    iv = base64.b64decode(AES_IV)
    cipher_text = base64.b64decode(cipher_text_b64)

    ciphertext, tag = cipher_text[:-GCM_TAG_LENGTH], cipher_text[-GCM_TAG_LENGTH:]

    cipher = AES.new(key, AES.MODE_GCM, nonce=iv, mac_len=GCM_TAG_LENGTH)
    decrypted_bytes = cipher.decrypt_and_verify(ciphertext, tag)

    return decrypted_bytes.decode("utf-8")


def main():
    url = "http://58.51.121.91:1883/imp/tongJi/video/api/video/v2/cameras/previewURLs"

    # 明文 JSON 数据
    payload = {
        "cameraIndexCode": "1b6383a80d3140b3a290f4b317d61d87",
        "protocol": "rtsp",
        "transmode": 1,
        "streamform": "rtp"
    }

    # 加密 JSON
    plain_text = json.dumps(payload, separators=(",", ":"))  # 保持紧凑格式，和 Java 一致
    encrypted_payload = aes_encrypt(plain_text)
    print("加密后的请求数据:", encrypted_payload)

    headers = {
        "Content-Type": "application/json"
    }

    # 注意这里用 data= 直接发加密字符串，不是 json=
    response = requests.post(url, data=encrypted_payload, headers=headers)

    print("状态码:", response.status_code)
    resp_text = response.text
    print("原始返回结果:", resp_text)

    try:
        decrypted = aes_decrypt(resp_text)
        print("解密结果:", decrypted)
    except Exception as e:
        print("解密失败:", str(e))


if __name__ == "__main__":
    main()
