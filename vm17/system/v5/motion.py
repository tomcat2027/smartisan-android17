from pathlib import Path
s=Path('overlay.py').read_text()
s=s.replace("if not re.fullmatch(r'res/anim/(activity", "if not re.fullmatch(r'res/anim/(screen_rotate_|rotation_animation_|task_open_|wallpaper_close_|voice_activity_|dream_activity_|launch_task_behind_|lock_screen_wallpaper_|cross_profile_apps_|resolver_launch_|activity_relaunch|full_screen_slide_).*xml',a) and not re.fullmatch(r'res/anim/(activity")
i=s.index("     assert entry in")
j=s.index("   (root/a)",i)
s=s[:i]+'''     key=struct.pack('<HBBI',8,0,1,int(ref,16))
     if entry.startswith(('integer/smartisan_screenRotate_', 'integer/config_screen_rotation_fade_')):
      duration=int(re.search('resource '+ref+' '+entry+r'\\s+\\(\\) (\\d+)',old)[1])
      replacement=struct.pack('<HBBI',8,0,16,duration)
     else:
      assert entry.startswith(('integer/config_activity','interpolator/')),entry
      match=re.search('resource (0x[0-9a-f]+) '+entry+r'\\b',new)
      assert match,entry
      replacement=struct.pack('<HBBI',8,0,1,int(match[1],16))
     assert key in data or replacement in data
     data=data.replace(key,replacement)
     print('REMAP',source,entry,ref,replacement.hex())
'''+s[j:]
s=s.split(" build('shade',")[0]
Path('v5/overlay.py').write_text(s)
