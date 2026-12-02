fn main() {
    #[cfg(windows)]
    {
        let mut res = winresource::WindowsResource::new();
        res.set_icon("icons/icon.ico");

        let version = env!("CARGO_PKG_VERSION");
        res.set("CompanyName", "Goon");
        res.set("ProductName", "Goon Client");
        res.set("FileDescription", "Goon Client");
        res.set("LegalCopyright", "© 2026 Goon");
        res.set("OriginalFilename", "goonclient.exe");
        res.set("InternalName", "goonclient");
        res.set("FileVersion", version);
        res.set("ProductVersion", version);

        res.compile()
            .expect("failed to embed Windows icon resource");
    }
}
