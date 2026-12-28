from zipfile import ZipFile
with ZipFile('native-test.apk') as source, ZipFile('drawer-input.apk','w') as dest:
    for item in source.infolist():
        if item.filename.startswith('META-INF/') and item.filename.upper().endswith(('.SF','.RSA','.DSA','.EC','MANIFEST.MF')):
            continue
        data=open('drawer-manifest.bin','rb').read() if item.filename=='AndroidManifest.xml' else source.read(item)
        dest.writestr(item,data,compresslevel=1)
