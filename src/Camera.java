package r2;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
public class Camera extends Base implements SurfaceHolder.Callback {
    SurfaceView preview;
    android.hardware.Camera camera;
    int index;
    boolean busy, resumed;
    Uri last;
    void show() {
        clear(Color.BLACK);
        String u = db.getString("last", "");
        if (!u.isEmpty())
            last = Uri.parse(u);
        LinearLayout top = add(root, row(), 54);
        flash = cell(top, icon("ic_flash_off_normal", "闪光灯", this::flashMode), 60);
        cell(top, txt("照片", 16, 0xffedc563), 0);
        videoKey = cell(top, tap(txt("录像", 16, white), this::video), 72);
        cell(top, tap(txt("定时", 16, white), this::delay), 72);
        FrameLayout frame = add(root, new FrameLayout(this), 0);
        preview = new SurfaceView(this);
        frame.addView(preview, new FrameLayout.LayoutParams(-1, -1, 17));
        preview.getHolder().addCallback(this);
        preview.setOnClickListener(v -> {
            try {
                if (camera != null && !busy)
                    camera.autoFocus(null);
            } catch (Exception ignored) {
            }
        });
        LinearLayout bottom = add(root, row(), 112);
        FrameLayout gallery = cell(bottom, new FrameLayout(this), 0);
        gallery.addView(txt("相册", 16, white));
        thumbnail = new ImageView(this);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setBackground(art("bg_thumbnail"));
        thumbnail.setClipToOutline(true);
        thumbnail.setVisibility(View.GONE);
        gallery.addView(thumbnail, new FrameLayout.LayoutParams(dp(49), dp(49), 17));
        updateThumbnail();
        gallery.setContentDescription("相册");
        tap(gallery, () -> {
            if (recording != null)
                return;
            if (last != null) {
                try {
                    String type = getContentResolver().getType(last);
                    if (type != null) {
                        open(new Intent(Intent.ACTION_VIEW).setDataAndType(last, type).addFlags(1));
                        return;
                    }
                } catch (Exception ignored) {
                }
            }
            open(new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*"));
        });
        ImageView button = cell(bottom, tap(img("ic_shutter_icon"), this::capture), 88);
        button.setContentDescription("拍照");
        button.setBackground(art("bg_shutter_normal"));
        LinearLayout side = cell(bottom, row(), 0);
        cell(side, icon("ic_camera_switch_normal", "切换镜头", () -> {
            if (busy)
                return;
            int n = android.hardware.Camera.getNumberOfCameras();
            if (n <= 1) {
                toast("当前只有一个镜头");
                return;
            }
            close();
            index = (index + 1) % n;
            start();
        }), 60);
        if (checkSelfPermission("android.permission.CAMERA") != 0)
            permission();
    }
    ImageView thumbnail;
    void updateThumbnail() {
        Uri item = last;
        if (item == null)
            return;
        new Thread(() -> {
            try {
                Bitmap b =
                    getContentResolver().loadThumbnail(item, new android.util.Size(180, 180), null);
                runOnUiThread(() -> {
                    if (!isDestroyed() && item.equals(last)) {
                        thumbnail.setImageBitmap(b);
                        thumbnail.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception ignored) {
            }
        }).start();
    }
    TextView videoKey;
    android.media.MediaRecorder recording;
    ParcelFileDescriptor output;
    Uri clip;
    int direction;
    void video() {
        if (recording != null) {
            endVideo(true);
            return;
        }
        if (busy)
            return;
        if (camera == null) {
            permission();
            return;
        }
        if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, 2);
            return;
        }
        busy = true;
        try {
            ContentValues data = new ContentValues();
            data.put("_display_name", "R2_" + System.currentTimeMillis() + ".mp4");
            data.put("mime_type", "video/mp4");
            data.put("relative_path", "DCIM/R2");
            data.put("is_pending", 1);
            clip = getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, data);
            output = getContentResolver().openFileDescriptor(clip, "rw");
            android.media.CamcorderProfile profile = android.media.CamcorderProfile.get(index,
                android.media.CamcorderProfile.hasProfile(
                    index, android.media.CamcorderProfile.QUALITY_720P)
                    ? android.media.CamcorderProfile.QUALITY_720P
                    : android.media.CamcorderProfile.QUALITY_HIGH);
            camera.stopPreview();
            camera.unlock();
            recording = new android.media.MediaRecorder();
            recording.setCamera(camera);
            recording.setAudioSource(android.media.MediaRecorder.AudioSource.CAMCORDER);
            recording.setVideoSource(android.media.MediaRecorder.VideoSource.CAMERA);
            recording.setProfile(profile);
            recording.setOrientationHint(direction);
            recording.setOutputFile(output.getFileDescriptor());
            recording.setPreviewDisplay(preview.getHolder().getSurface());
            recording.setOnErrorListener((r, w, e) -> {
                if (r == recording)
                    endVideo(false);
            });
            recording.prepare();
            recording.start();
            videoKey.setText("停止");
            videoKey.setTextColor(0xffff5448);
        } catch (Exception e) {
            android.util.Log.w("R2Camera", "video", e);
            endVideo(false);
        }
    }
    void endVideo(boolean save) {
        boolean ok = false;
        if (recording != null) {
            if (save)
                try {
                    recording.stop();
                    ok = true;
                } catch (RuntimeException ignored) {
                }
            recording.release();
            recording = null;
        }
        if (output != null)
            try {
                output.close();
            } catch (IOException ignored) {
            } finally {
                output = null;
            }
        if (clip != null) {
            try {
                if (ok) {
                    ContentValues done = new ContentValues();
                    done.put("is_pending", 0);
                    ok = getContentResolver().update(clip, done, null, null) > 0;
                    if (ok) {
                        last = clip;
                        updateThumbnail();
                        db.edit().putString("last", clip.toString()).apply();
                    }
                }
                if (!ok)
                    getContentResolver().delete(clip, null, null);
            } catch (Exception e) {
                ok = false;
            }
            clip = null;
        }
        videoKey.setText("录像");
        videoKey.setTextColor(white);
        toast(ok ? "视频已保存" : "无法保存视频，请确认设备支持录像并录制足够时长");
        close();
        if (resumed)
            start();
    }
    int seconds;
    ImageView flash;
    void delay() {
        new AlertDialog.Builder(this)
            .setTitle("定时拍照")
            .setItems(new String[] {"关闭", "3 秒", "5 秒", "10 秒"},
                (d, i) -> {
                    seconds = new int[] {0, 3, 5, 10}[i];
                    toast(seconds == 0 ? "已关闭定时" : "延时 " + seconds + " 秒");
                })
            .show();
    }
    void flashMode() {
        if (busy)
            return;
        if (camera == null) {
            permission();
            return;
        }
        try {
            android.hardware.Camera.Parameters p = camera.getParameters();
            List<String> modes = p.getSupportedFlashModes();
            if (modes == null || modes.size() < 2) {
                toast("该镜头不支持闪光灯");
                return;
            }
            List<String> available = new ArrayList<>(Arrays.asList("off", "auto", "on"));
            available.retainAll(modes);
            if (available.isEmpty())
                return;
            String next = available.get((available.indexOf(p.getFlashMode()) + 1) % available.size());
            p.setFlashMode(next);
            camera.setParameters(p);
            flash.setImageDrawable(
                art("ic_flash_" + (next.equals("auto") ? "auto_on" : next) + "_normal"));
        } catch (Exception e) {
            toast("无法切换闪光灯");
        }
    }
    Runnable timer = () -> {
        busy = false;
        if (resumed && camera != null)
            take();
    };
    void permission() {
        if (checkSelfPermission("android.permission.CAMERA") != 0)
            requestPermissions(new String[] {"android.permission.CAMERA"}, 1);
        else
            start();
    }
    public void onRequestPermissionsResult(int c, String[] p, int[] r) {
        super.onRequestPermissionsResult(c, p, r);
        if (c == 2) {
            if (r.length > 0 && r[0] == 0) {
                toast("麦克风已授权，再次点击录像开始");
            } else
                toast("录像需要麦克风权限");
            return;
        }
        if (r.length > 0 && r[0] == 0)
            start();
        else
            toast("需要相机权限才能预览");
    }
    public void surfaceCreated(SurfaceHolder h) {
        start();
    }
    public void surfaceChanged(SurfaceHolder h, int f, int w, int b) {
        start();
    }
    public void surfaceDestroyed(SurfaceHolder h) {
        if (recording != null) {
            resumed = false;
            endVideo(true);
        }
        close();
    }
    protected void onResume() {
        super.onResume();
        resumed = true;
        start();
    }
    protected void onPause() {
        resumed = false;
        if (recording != null)
            endVideo(true);
        close();
        super.onPause();
    }
    void close() {
        root.removeCallbacks(timer);
        flash.setImageDrawable(art("ic_flash_off_normal"));
        if (camera != null) {
            camera.release();
            camera = null;
        }
        busy = false;
    }
    void start() {
        if (!resumed || camera != null || !preview.getHolder().getSurface().isValid()
            || checkSelfPermission("android.permission.CAMERA") != 0)
            return;
        try {
            camera = android.hardware.Camera.open(index);
            android.hardware.Camera.CameraInfo info = new android.hardware.Camera.CameraInfo();
            android.hardware.Camera.getCameraInfo(index, info);
            int rotation = getDisplay().getRotation() * 90;
            boolean front = info.facing == 1;
            int angle = (info.orientation + (front ? rotation : -rotation) + 360) % 360;
            camera.setDisplayOrientation(front ? (360 - angle) % 360 : angle);
            android.hardware.Camera.Parameters p = camera.getParameters();
            p.setRotation(angle);
            direction = angle;
            if (p.getSupportedFocusModes().contains("continuous-picture"))
                p.setFocusMode("continuous-picture");
            camera.setParameters(p);
            android.hardware.Camera.Size s = p.getPreviewSize();
            View frame = (View) preview.getParent();
            float aspect = angle % 180 == 0 ? (float) s.width / s.height : (float) s.height / s.width;
            int w = Math.min(frame.getWidth(), Math.round(frame.getHeight() * aspect));
            if (w > 0)
                preview.setLayoutParams(new FrameLayout.LayoutParams(w, Math.round(w / aspect), 17));
            camera.setPreviewDisplay(preview.getHolder());
            camera.startPreview();
        } catch (Exception e) {
            close();
            toast("镜头不可用，可切换系统相机");
        }
    }
    void capture() {
        if (recording != null) {
            endVideo(true);
            return;
        }
        if (busy)
            return;
        if (seconds > 0 && camera != null) {
            busy = true;
            toast(seconds + " 秒后拍照");
            root.postDelayed(timer, seconds * 1000);
            return;
        }
        take();
    }
    void take() {
        if (busy)
            return;
        if (camera == null) {
            permission();
            return;
        }
        busy = true;
        try {
            camera.takePicture(null, null, (jpg, c) -> {
                busy = false;
                if (c == camera)
                    try {
                        c.startPreview();
                    } catch (Exception ignored) {
                    }
                new Thread(() -> save(jpg)).start();
            });
        } catch (Exception e) {
            busy = false;
            toast("拍照失败");
        }
    }
    void save(byte[] jpeg) {
        ContentValues v = new ContentValues();
        v.put("_display_name", "R2_" + System.currentTimeMillis() + ".jpg");
        v.put("mime_type", "image/jpeg");
        v.put("relative_path", "DCIM/R2");
        v.put("is_pending", 1);
        Uri uri = null;
        ContentResolver cr = getContentResolver();
        try {
            uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            try (OutputStream out = cr.openOutputStream(uri)) {
                out.write(jpeg);
            }
            v.clear();
            v.put("is_pending", 0);
            if (cr.update(uri, v, null, null) == 0)
                throw new IOException();
            last = uri;
            updateThumbnail();
            db.edit().putString("last", uri.toString()).apply();
            runOnUiThread(() -> toast("照片已保存"));
        } catch (Exception e) {
            if (uri != null)
                cr.delete(uri, null, null);
            runOnUiThread(() -> toast("无法保存照片"));
        }
    }
}
