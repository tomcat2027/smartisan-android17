exec(open('patch.py').read().split("stub('ext")[0])
stub('apps/wallet/com/smartisanos/wallet/util/CommonUtils','getDeviceIMEI','const-string v0, ""\n    return-object v0')
