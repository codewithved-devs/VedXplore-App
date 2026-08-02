package com.example.vedcreationapp.Fragment;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiofx.Visualizer;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.vedcreationapp.BarVisualizerView;
import com.example.vedcreationapp.R;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class EntertainmentFragment extends Fragment {

    TextView tvEntertainmentSongName, tvEntertainmentCurrentTime, tvEntertainmentEndTime;
    ImageView ivEntertainmentSongCoverPage, ivEntertainmentPrevious, ivEntertainmentBackward,
    ivEntertainmentPlay, ivEntertainmentForward, ivEntertainmentNext,
    ivShuffle, ivRepeat;
    SeekBar sbEntertainmentSongProgress, volumeSeekBar;



    private int currentIndex = 0;
    private boolean isShuffle = false;
    private boolean isRepeat = false;
    MediaPlayer mMediaPlayer;
    AudioManager audioManager;
    private Visualizer mVisualizer;
    private Handler handler = new Handler();
    private boolean isUserSeeking = false;

    ArrayList<Integer> songArrayList = new ArrayList<>();
    ArrayList<String> songTitles = new ArrayList<>();
    ArrayList<Integer> songImageList = new ArrayList<>();
    BarVisualizerView barVisualizer;



    private final Runnable updateSeekBarRunnable = new Runnable() {

        @Override

        public void run() {

            if (mMediaPlayer != null && !isUserSeeking) {
                int current = mMediaPlayer.getCurrentPosition();
                sbEntertainmentSongProgress.setProgress(current);
                tvEntertainmentCurrentTime.setText(formatTime(current));
            }

            handler.postDelayed(this, 500);
        }
    };



    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.RECORD_AUDIO)

                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(getActivity(),

                    new String[]{Manifest.permission.RECORD_AUDIO}, 1);

        }

        View view = inflater.inflate(R.layout.fragment_entertainment, container, false);

        // Bind views

        tvEntertainmentSongName = view.findViewById(R.id.tvEntertainmentSongName);
        tvEntertainmentCurrentTime = view.findViewById(R.id.tvEntertainmentCurrentTime);
        tvEntertainmentEndTime = view.findViewById(R.id.tvEntertainmentEndTime);
        ivEntertainmentSongCoverPage = view.findViewById(R.id.ivEntertainmentSongCoverPage);
        ivEntertainmentPrevious = view.findViewById(R.id.ivEntertainmentPrevious);
        ivEntertainmentBackward = view.findViewById(R.id.ivEntertainmentBackward);
        ivEntertainmentPlay = view.findViewById(R.id.ivEntertainmentPlay);
        ivEntertainmentForward = view.findViewById(R.id.ivEntertainmentForward);
        ivEntertainmentNext = view.findViewById(R.id.ivEntertainmentNext);
        ivShuffle = view.findViewById(R.id.ivEntertainmentShuffle);
        ivRepeat = view.findViewById(R.id.ivEntertainmentRepeat);
        sbEntertainmentSongProgress = view.findViewById(R.id.sbEntertainmentSongProgress);
        volumeSeekBar = view.findViewById(R.id.volumeSeekBar);
        barVisualizer = view.findViewById(R.id.barVisualizer);
        Button btnSongList = view.findViewById(R.id.btnSongList);

        // Add songs
        songArrayList.add(R.raw.kesariya_tera);

        songArrayList.add(R.raw.tum_se);

        songArrayList.add(R.raw.salaam_aaya);

        songArrayList.add(R.raw.heeriye);

        songArrayList.add(R.raw.khairiyat);

        songArrayList.add(R.raw.o_maahi);

        songArrayList.add(R.raw.raataan_lambiyan);

        songArrayList.add(R.raw.shayad);

        songArrayList.add(R.raw.shiddat);

        songArrayList.add(R.raw.tum_hi_ho);





        songTitles.add("Kesariya");

        songTitles.add("Tum Se");

        songTitles.add("Salaam Aaya");

        songTitles.add("Heeriye");

        songTitles.add("Khairiyat");

        songTitles.add("O Maahi");

        songTitles.add("Raataan Lambiyan");

        songTitles.add("Shayad");

        songTitles.add("Shiddat");

        songTitles.add("Tum Hi Ho");





        songImageList.add(R.drawable.kesariya_cover);

        songImageList.add(R.drawable.tumse_cover);

        songImageList.add(R.drawable.salaamaaya_cover);

        songImageList.add(R.drawable.heeriye_cover);

        songImageList.add(R.drawable.khairiyat_cover);

        songImageList.add(R.drawable.o_maahi_cover);

        songImageList.add(R.drawable.rataan_lambiyan_cover);

        songImageList.add(R.drawable.shayad_cover);

        songImageList.add(R.drawable.shayad_cover);

        songImageList.add(R.drawable.tumhiho_cover);



        // Volume Control

        if (getActivity() != null) {

            audioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);

            if (audioManager != null) {

                int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);

                int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);

                volumeSeekBar.setMax(maxVolume);

                volumeSeekBar.setProgress(currentVolume);

                volumeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

                    @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);

                    }

                    @Override public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override public void onStopTrackingTouch(SeekBar seekBar) {}

                });

            }

        }



        // Play first song

        playSong(currentIndex);



        // SeekBar

        sbEntertainmentSongProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

            @Override public void onStartTrackingTouch(SeekBar seekBar) { isUserSeeking = true; }



            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                if (fromUser) tvEntertainmentCurrentTime.setText(formatTime(progress));

            }



            @Override public void onStopTrackingTouch(SeekBar seekBar) {

                isUserSeeking = false;

                mMediaPlayer.seekTo(seekBar.getProgress());

            }

        });



        // Controls

        ivEntertainmentPlay.setOnClickListener(v -> {

            if (mMediaPlayer != null) {

                if (mMediaPlayer.isPlaying()) {

                    mMediaPlayer.pause();

                    animatePlayPause(ivEntertainmentPlay, R.drawable.icon_play);

                } else {

                    mMediaPlayer.start();

                    animatePlayPause(ivEntertainmentPlay, R.drawable.icon_pause);

                }

            }

        });



        ivEntertainmentNext.setOnClickListener(v -> nextSong());



        ivEntertainmentPrevious.setOnClickListener(v -> {

            currentIndex = (currentIndex - 1 + songArrayList.size()) % songArrayList.size();

            playSong(currentIndex);

        });



        ivEntertainmentForward.setOnClickListener(v -> {

            if (mMediaPlayer != null) {

                mMediaPlayer.seekTo(Math.min(mMediaPlayer.getCurrentPosition() + 10000, mMediaPlayer.getDuration()));

            }

        });



        ivEntertainmentBackward.setOnClickListener(v -> {

            if (mMediaPlayer != null) {

                mMediaPlayer.seekTo(Math.max(mMediaPlayer.getCurrentPosition() - 10000, 0));

            }

        });



        ivShuffle.setOnClickListener(v -> {

            isShuffle = !isShuffle;

            ivShuffle.setAlpha(isShuffle ? 1f : 0.5f);

        });



        ivRepeat.setOnClickListener(v -> {

            isRepeat = !isRepeat;

            ivRepeat.setAlpha(isRepeat ? 1f : 0.5f);

        });



        btnSongList.setOnClickListener(v -> showSongListDialog());



        return view;

    }



    private void nextSong() {

        if (isShuffle) {

            Random rand = new Random();

            currentIndex = rand.nextInt(songArrayList.size());

        } else {

            currentIndex = (currentIndex + 1) % songArrayList.size();

        }

        playSong(currentIndex);

    }



    private void playSong(int index) {

        if (mMediaPlayer != null) mMediaPlayer.release();

        if (mVisualizer != null) {

            mVisualizer.setEnabled(false);

            mVisualizer.release();

            mVisualizer = null;

        }



        mMediaPlayer = MediaPlayer.create(getActivity(), songArrayList.get(index));

        if (mMediaPlayer == null) return;



        mMediaPlayer.start();

        tvEntertainmentSongName.setText(songTitles.get(index));

        ivEntertainmentSongCoverPage.setImageResource(songImageList.get(index));



        int duration = mMediaPlayer.getDuration();

        sbEntertainmentSongProgress.setMax(duration);

        tvEntertainmentEndTime.setText(formatTime(duration));



        handler.removeCallbacks(updateSeekBarRunnable);

        handler.post(updateSeekBarRunnable);

        setupVisualizer(mMediaPlayer.getAudioSessionId());



        mMediaPlayer.setOnCompletionListener(mp -> {

            if (isRepeat) {

                playSong(currentIndex);

            } else {

                nextSong();

            }

        });



        animatePlayPause(ivEntertainmentPlay, R.drawable.icon_pause);

    }



    private void showSongListDialog() {

        if (getContext() == null) return;



        String[] songs = songTitles.toArray(new String[0]);



        new android.app.AlertDialog.Builder(getContext())

                .setTitle("Select a Song")

                .setItems(songs, (dialog, which) -> {

                    currentIndex = which;

                    playSong(currentIndex);

                })

                .setNegativeButton("Cancel", null)

                .show();

    }



    private void animatePlayPause(ImageView view, int newIconResId) {

        view.animate().scaleX(0f).scaleY(0f).alpha(0f).setDuration(150)

                .withEndAction(() -> {

                    view.setImageResource(newIconResId);

                    view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(150).start();

                }).start();

    }



    private void setupVisualizer(int audioSessionId) {

        try {

            mVisualizer = new Visualizer(audioSessionId);

            mVisualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);

            mVisualizer.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {

                @Override public void onWaveFormDataCapture(Visualizer visualizer, byte[] bytes, int rate) {

                    if (barVisualizer != null) barVisualizer.updateVisualizer(bytes);

                }

                @Override public void onFftDataCapture(Visualizer visualizer, byte[] bytes, int rate) {}

            }, Visualizer.getMaxCaptureRate() / 2, true, false);

            mVisualizer.setEnabled(true);

        } catch (Exception e) {

            Log.e("VisualizerError", "Visualizer setup failed", e);

        }

    }



    private String formatTime(int millis) {

        return String.format("%02d:%02d",

                TimeUnit.MILLISECONDS.toMinutes(millis),

                TimeUnit.MILLISECONDS.toSeconds(millis) % 60);

    }



    @Override

    public void onDestroy() {

        super.onDestroy();

        if (mVisualizer != null) mVisualizer.release();

        if (mMediaPlayer != null) mMediaPlayer.release();

        handler.removeCallbacks(updateSeekBarRunnable);

    }



    @Override

    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,

                                           @NonNull int[] grantResults) {

        if (requestCode == 1 && grantResults.length > 0 &&

                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            Log.d("PermissionCheck", "RECORD_AUDIO permission granted");

        } else {

            Log.e("PermissionCheck", "RECORD_AUDIO permission denied");

        }

    }

}
