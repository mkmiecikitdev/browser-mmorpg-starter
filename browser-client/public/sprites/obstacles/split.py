from PIL import Image
import os
import sys

def split_image(image_path):
    # Wczytanie obrazu
    img = Image.open(image_path)
    
    # Sprawdzenie rozmiaru obrazu
    if img.size != (256, 256):
        raise ValueError("Obraz musi mieć rozmiar 256x256 pikseli.")

    # Podzielenie obrazu na 4 części
    top_left = img.crop((0, 0, 128, 128))
    top_right = img.crop((128, 0, 256, 128))
    bottom_left = img.crop((0, 128, 128, 256))
    bottom_right = img.crop((128, 128, 256, 256))
    
    # Uzyskanie ścieżki i nazwy pliku
    base_name = os.path.basename(image_path)
    file_name, ext = os.path.splitext(base_name)
    
    # Tworzenie nowych nazw plików
    top_left.save(f"{file_name}_tl{ext}")
    top_right.save(f"{file_name}_tr{ext}")
    bottom_left.save(f"{file_name}_bl{ext}")
    bottom_right.save(f"{file_name}_br{ext}")
    
    print("Obraz został podzielony i zapisany.")

if __name__ == "__main__":
    if len(sys.argv) != 2:
        print("Użycie: python split_image.py <ścieżka_do_obrazu>")
        sys.exit(1)

    image_path = sys.argv[1]

    # Sprawdzenie czy plik istnieje
    if not os.path.isfile(image_path):
        print(f"Plik {image_path} nie istnieje.")
        sys.exit(1)

    try:
        split_image(image_path)
    except Exception as e:
        print(f"Wystąpił błąd: {e}")
