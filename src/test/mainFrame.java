package test;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import javax.sound.sampled.*;

public class mainFrame extends JFrame {

    private JFrame mainFrame = null;
    public int index; // 현재 재생되고 잇는 노래의 인덱스 저장
    boolean musicPlay = false; // 노래 재생 여부확인
    MiniPlayerBar miniPlayerBar;
    File file;
    Clip clip;
    long pausePos = 0; // 노래가 멈춘 시간

    static class Song {
        String artist;
        String title;
        String imgPath;
        String musicPath;

        Song(String artist, String title, String imgPath, String musicPath) {
            this.artist = artist;
            this.title = title;
            this.imgPath = imgPath;
            this.musicPath = musicPath;
        }
    }

    Song[] songs = {
            new Song("프로미스나인", "stay this way", "src/test/img/stay this way.jpg","src/test/audio/프로미스나인 - Stay This Way .wav"),
            new Song("프로미스나인", "Feel good", "src/test/img/feelgood.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
            new Song("프로미스나인", "like Better", "src/test/img/like better.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
            new Song("프로미스나여", "airplane mode", "src/test/img/airplane mode.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
            new Song("프로미스나인", "attitude", "src/test/img/attitude.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
            new Song("프로미스나여", "DM", "src/test/img/DM.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
            new Song("프로미스나여", "#menow", "src/test/img/attitude.jpg","src/test/audio/프로미스나인 - Feel Good.wav"),
    };


    Song[] currentList = songs; // 현재 선택된 플레이 리스트 배열
    int currentListIndex = 0; // 현재 선택된 플레이리스트의 인덱스



    // 전역함수로 정의한 노래일시정지 기능
    public void pauseSong() {
        if (clip != null && clip.isRunning()) {
            pausePos = clip.getMicrosecondPosition();
            clip.stop();
            musicPlay = false;
        }
    }

    // 전역함수로 정의한 노래이어가기 기능
    public void resumeSong() {
        if (clip != null && !clip.isRunning()) {
            clip.setMicrosecondPosition(pausePos);
            clip.start();
            musicPlay = true;
        }
    }




    public class MiniPlayerBar extends JPanel{
        ImageIcon MiniBar_AlbumIcon;
        JLabel MiniBar_Title;
        JLabel MiniBar_AlbumLabel;
        JLabel MiniBar_Artist;
        JButton MiniBar_SongButton;

        // 초기화면 설정 (아무 노래도 클릭되지 않은 상태)
        MiniPlayerBar(){
            setLayout(null);
            setBounds(10,355, 380,50);
            setBackground(Color.GRAY);
            MiniBar_AlbumIcon = new ImageIcon("src/test/img/음표.jpg");
            Image albumImg = MiniBar_AlbumIcon.getImage();
            Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
            MiniBar_AlbumLabel = new JLabel(scaledAlbumIcon);
            MiniBar_AlbumLabel.setBounds(5, 5, 40, 40);
            add(MiniBar_AlbumLabel);
            // 노래 제목
            MiniBar_Title = new JLabel("현재 재생중인 곡이 없습니다~~🎵");
            MiniBar_Title.setBounds(50, 4, 310, 15);
            add(MiniBar_Title);
            // 가수 이름
            MiniBar_Artist = new JLabel();
            MiniBar_Artist.setBounds(50, 23, 310, 13);
            add(MiniBar_Artist);
            MiniBar_SongButton = new JButton("▶");
            add(MiniBar_SongButton);
            if(!musicPlay){
                MiniBar_SongButton.setVisible(false);
            }

            MiniBar_SongButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    JButton btn = (JButton)e.getSource();
                    if(musicPlay) {
                        musicPlay = false;
                        pauseSong();
                        btn.setText("▶");
                    }
                    else{
                        musicPlay = true;
                        resumeSong();
                        btn.setText("⏸");
                    }
                }
            });

        }
        // 클릭된 노래에 대한 정보를 출력
        public void updateSong(Song song){
            MiniBar_SongButton.setVisible(true);
            MiniBar_Title.setText(song.title);
            MiniBar_Artist.setText(song.artist);
            MiniBar_SongButton.setBounds(310,0,50,50);
            Font TextSize = MiniBar_SongButton.getFont();
            MiniBar_SongButton.setFont(TextSize.deriveFont(15f));
            // 노래끄기 또는 노래재생
            if(!musicPlay){
                MiniBar_SongButton.setText("▶");
            }else{
                MiniBar_SongButton.setText("⏸");
            }
            MiniBar_AlbumIcon = new ImageIcon(song.imgPath);
            Image albumImg = MiniBar_AlbumIcon.getImage();
            Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
            MiniBar_AlbumLabel.setIcon(scaledAlbumIcon);
            repaint();
            revalidate();
        }

    }



    public mainFrame() {
        mainFrame = this; // 현재 작동하는 메인프레임
        setTitle("KK MUSIC"); // 메인프레임에 이름
        setBackground(Color.BLACK);

        setLayout(new BorderLayout(0, 5)); // 전체적인 배치관리자를 borderLayout으로 설정
        Container c = getContentPane(); // 컨텐트팬 가져오기
        miniPlayerBar = new MiniPlayerBar();
        miniPlayerBar.setBounds(10,355, 380,50);
        add(miniPlayerBar);

        // mainFrame 내부에 추가 =======================================================================================================
        // 노래패널을 클릭하면 나타나는 새로운 JFrame
            class SongDetailFrame extends JFrame {
            SongDetailFrame songDetailFrame = null; // 자기 자신의 Frame

            //클래스 생성자, 이때 클래스를 만들 떄는 클릭된 패널의 노래정보와 패널이 클릭된 메인프레임의 정보를 매개변수로 받는다.
            SongDetailFrame(JFrame mainFrame, MiniPlayerBar miniPlayerBar) {
                songDetailFrame = this;
                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                musicPlay = true;

                if(currentListIndex >= currentList.length){
                    currentListIndex = (currentListIndex + 1) % currentList.length;
                }


                try{
                    file = new File(currentList[currentListIndex].musicPath);
                    AudioInputStream ais = AudioSystem.getAudioInputStream(file);
                    clip = AudioSystem.getClip();
                    clip.open(ais);   // 곡 로드
                    clip.start();
                }
                catch (Exception ex){
                    ex.printStackTrace();
                }



                class BackPanel extends JPanel{
                    JButton backButton = null ;
                    BackPanel(){
                        setBackground(Color.GRAY);
                        backButton = new JButton("뒤로가기");
                        add(backButton);
                        backButton.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if(miniPlayerBar != null){
                                    miniPlayerBar.updateSong(currentList[currentListIndex]);
                                }
                                songDetailFrame.setVisible(false); // 현재 만들어진 프레임을 안보이게 하고
                                mainFrame.setVisible(true); // 메인프레임화면을 보이게 한다.
                                songDetailFrame.dispose(); // 그리고 현재 프레임을 닫는다.
                            }
                        });
                    }
                }

                // 좋아요 기능, 싫어요 기능, 플리추가 기능
                class MusicOption2 extends JPanel{
                    MusicOption2(){

                    }
                }

                // 노래재생 시간과 일치하게 움직이는 슬라이드 바 기능
                class MusicOption3 extends JPanel{
                    JSlider progressSlider = null;
                    MusicOption3(){
                        progressSlider = new JSlider(0, 1000);

                    }
                }

                class MusicOption extends JPanel {
                    MusicOption() {
                        setBackground(Color.LIGHT_GRAY);
                        setLayout(new FlowLayout());
                        setBounds(15, 280, 380, 50);
                        JButton afterButton = new JButton("⏭");
                        JButton beforeButton = new JButton("⏮");
                        JButton startAndStop = new JButton("⏸");
                        JButton repeatButton = new JButton("🔁");
                        JButton soundZeroButton = new JButton("🔇");



                        // 다음버튼을 눌렀을 때 발생하는 이벤트
                        afterButton.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if(musicPlay){
                                    clip.close();
                                }
                                currentListIndex = (currentListIndex + 1) % currentList.length;
                                new SongDetailFrame(mainFrame, miniPlayerBar);
                                songDetailFrame.setVisible(false);
                            }
                        });
                        // 이전버튼을 눌렀을 때 발생하는 이벤트
                        beforeButton.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                if(musicPlay){
                                    clip.close();
                                }
                                currentListIndex = (currentListIndex - 1 + currentList.length) % currentList.length;
                                new SongDetailFrame(mainFrame, miniPlayerBar);
                                songDetailFrame.setVisible(false);
                            }
                        });

                        // 재생 및 정지 버튼을 눌렀을 때 발생하는 이벤트
                        startAndStop.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                JButton btn = (JButton)e.getSource();
                                if(musicPlay) {
                                    musicPlay = false;
                                    pauseSong();
                                    btn.setText("▶");
                                }
                                else{
                                    musicPlay = true;
                                    resumeSong();
                                    btn.setText("⏸");
                                }
                            }
                        });

                        // 반복버튼을 눌렀을 때 발생하는 이벤트
                        repeatButton.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {

                            }
                        });

                        // 음소거 버튼능 눌렀을 때 발생하는 이벤트
                        soundZeroButton.addActionListener(new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent e) {

                            }
                        });
                        add(soundZeroButton);
                        add(beforeButton);
                        add(startAndStop);
                        add(afterButton);
                        add(repeatButton);
                    }
                }



                class subMainPanel extends JPanel{
                    JPanel imgAndArtistTitle = null;
                    ImageIcon albumIcon = null,scaledAlbumIcon = null;
                    JLabel albumLabel= null,artist= null,title = null;
                    Image albumImg= null,scaledAlbumImg= null;

                    subMainPanel(){
                        imgAndArtistTitle = new JPanel();
                        imgAndArtistTitle.setLayout(null);
                        imgAndArtistTitle.setBackground(Color.GRAY);
                        imgAndArtistTitle.setBounds(15, 5, 380, 250);

                        // 표지
                        albumIcon = new ImageIcon(currentList[currentListIndex].imgPath);
                        albumImg = albumIcon.getImage();
                        scaledAlbumImg = albumImg.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                        scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
                        albumLabel = new JLabel(scaledAlbumIcon);
                        albumLabel.setBounds(5, 5, 380, 200);
                        imgAndArtistTitle.add(albumLabel);

                        // 가수
                        artist = new JLabel(currentList[currentListIndex].artist);
                        artist.setBounds(5, 210, 420, 20);
                        artist.setBackground(Color.LIGHT_GRAY);
                        artist.setOpaque(true);
                        imgAndArtistTitle.add(artist);

                        // 제목
                        title = new JLabel(currentList[currentListIndex].title);
                        title.setBackground(Color.LIGHT_GRAY);
                        title.setOpaque(true);
                        title.setBounds(5, 230, 420, 20);
                        imgAndArtistTitle.add(title);

                        setBackground(Color.GRAY);
                        setLayout(null);
                        add(imgAndArtistTitle);
                        add(new MusicOption());
                    }
                }


                setVisible(true);
                setTitle("곡 상세 정보"); // 새롭게 만들어진 SongDetailFrame에 이름
                setSize(420, 500); // 크기
                setLayout(new BorderLayout(0, 10)); // 배치관리자 설정

                add(new BackPanel(), BorderLayout.NORTH);
                add(new subMainPanel(),BorderLayout.CENTER);
            }
        }

        // 메인패널
        class MainPanel extends JPanel {
            JPanel contentPanel = null;
            MainPanel() {
                setBackground(Color.lightGray);
                setLayout(null);

                JPanel RecommendedSong = new JPanel();

                // ===== 노래를 보여주는 패널 (스크롤 추가) =====
                RecommendedSong.setBackground(Color.GRAY);
                RecommendedSong.setBounds(10, 45, 380, 300);
                RecommendedSong.setLayout(null);

                JLabel musicLabel = new JLabel("🎵 오늘은 이런 곡 어때요? 🎵");
                musicLabel.setHorizontalAlignment(JLabel.CENTER);
                musicLabel.setBackground(Color.lightGray);
                musicLabel.setBounds(5, 5, 370, 25);
                musicLabel.setOpaque(true);
                RecommendedSong.add(musicLabel);

                contentPanel = new JPanel();
                contentPanel.setLayout(null);
                contentPanel.setBackground(Color.GRAY);
                contentPanel.setPreferredSize(new Dimension(370, 7 * 45));

                // 각종 노래정보, 앨범사진, 가수, 노래제목이 담겨있는 패널의 배열을 노래의 갯수만큼 만든다
                JPanel[] musicInfos = new JPanel[currentList.length];

                for (int i = 0; i < currentList.length; i++) {
                    musicInfos[i] = new JPanel();
                    musicInfos[i].setLayout(null);
                    musicInfos[i].setBackground(Color.LIGHT_GRAY);
                    musicInfos[i].setBounds(5, (i * 45), 370, 40);

                    ImageIcon albumIcon = new ImageIcon(currentList[i].imgPath);
                    Image albumImg = albumIcon.getImage();
                    Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                    ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
                    JLabel albumLabel = new JLabel(scaledAlbumIcon);
                    albumLabel.setBounds(5, 0, 40, 40);
                    musicInfos[i].add(albumLabel);

                    JLabel titleLabel = new JLabel(currentList[i].title);
                    titleLabel.setBounds(50, 4, 310, 15);
                    musicInfos[i].add(titleLabel);

                    JLabel artistLabel = new JLabel(currentList[i].artist);
                    artistLabel.setBounds(50, 23, 310, 13);
                    musicInfos[i].add(artistLabel);

                    final int index = i;
                    musicInfos[i].addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if(musicPlay){
                                clip.close();
                            }
                            currentList = songs;
                            currentListIndex = index;

                            mainFrame.setVisible(false);
                            miniPlayerBar.updateSong(currentList[currentListIndex]);
                            new SongDetailFrame(mainFrame, miniPlayerBar);
                        }
                    });
                    contentPanel.add(musicInfos[i]);
                }



                class Searchbar extends JPanel{
                    JTextField search_info = null;
                    ImageIcon search_img = null, scaledIcon = null;
                    Image img = null, scaledImg = null;
                    JLabel imageLabel = null;

                    Searchbar(){
                        // 검색하는 텍스트 필드 추가
                        search_info = new JTextField();
                        search_info.setBounds(30, 1, 350, 28);
                        add(search_info);

                        // 검색창에 들어갈 이미지 추가
                        search_img = new ImageIcon("src/test/img/돋보기.png");
                        img = search_img.getImage();
                        scaledImg = img.getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                        scaledIcon = new ImageIcon(scaledImg);
                        imageLabel = new JLabel(scaledIcon);
                        imageLabel.setOpaque(true);
                        imageLabel.setBounds(0, 0, 30, 30);
                        add(imageLabel);


                        // 검색창 이벤트
                        search_info.addActionListener(new AbstractAction() {
                            private void updateMusicPanel(Song[] songsArray, int count, JPanel contentPanel, int[] originalIndexArr) {
                                contentPanel.removeAll();

                                if (count == 0) {
                                    JLabel noResultLabel = new JLabel("검색 결과가 없습니다.");
                                    noResultLabel.setHorizontalAlignment(JLabel.CENTER);
                                    noResultLabel.setBounds(0, 0, 370, 45);
                                    contentPanel.add(noResultLabel);
                                } else {
                                    // count만큼만 반복 (실제 검색된 노래만 표시)
                                    for (int i = 0; i < count; i++) {

                                        JPanel musicInfoPanel = new JPanel();
                                        musicInfoPanel.setLayout(null);
                                        musicInfoPanel.setBackground(Color.LIGHT_GRAY);
                                        musicInfoPanel.setBounds(5, (i * 45), 370, 40);

                                        // 앨범 이미지
                                        ImageIcon albumIcon = new ImageIcon(currentList[i].imgPath);
                                        Image albumImg = albumIcon.getImage();
                                        Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                                        ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
                                        JLabel albumLabel = new JLabel(scaledAlbumIcon);
                                        albumLabel.setBounds(5, 0, 40, 40);
                                        musicInfoPanel.add(albumLabel);

                                        // 노래 제목
                                        JLabel titleLabel = new JLabel(currentList[i].title);
                                        titleLabel.setBounds(50, 4, 310, 15);
                                        musicInfoPanel.add(titleLabel);

                                        // 가수 이름
                                        JLabel artistLabel = new JLabel(currentList[i].artist);
                                        artistLabel.setBounds(50, 23, 310, 13);
                                        musicInfoPanel.add(artistLabel);

                                        // 클릭 이벤트
                                        final int index = i;
                                        musicInfoPanel.addMouseListener(new MouseAdapter() {
                                            @Override
                                            public void mouseClicked(MouseEvent e) {
                                                if(musicPlay){
                                                    clip.close();
                                                }
                                                currentListIndex = index;
                                                currentList = songsArray;
                                                mainFrame.setVisible(false);
                                                new SongDetailFrame(mainFrame, miniPlayerBar);
                                            }
                                        });
                                        contentPanel.add(musicInfoPanel);
                                    }
                                }
                                contentPanel.setPreferredSize(new Dimension(370, Math.max(count * 45, 45)));
                                contentPanel.revalidate();
                                contentPanel.repaint();
                            }


                            // 이벤트 발생시 발생! =======================================================================================================
                            @Override
                            public void actionPerformed(ActionEvent e) {
                                String searchKeyword = search_info.getText().trim();

                                if (searchKeyword.isEmpty()) {
                                    currentList = songs;
                                    updateMusicPanel(currentList, currentList.length, contentPanel, null);
                                } else {
                                    Song[] searchResults = new Song[currentList.length];
                                    int[] searchResultsIndex = new int[currentList.length];
                                    int resultCount = 0;
                                    for (int i = 0; i < currentList.length; i++) {
                                        Song song = currentList[i];
                                        if (song.title.contains(searchKeyword) || song.artist.contains(searchKeyword)) {
                                            searchResults[resultCount] = song;
                                            searchResultsIndex[resultCount] = i;
                                            resultCount++;
                                        }
                                    }
                                    Song[] saveArr = new Song[resultCount];
                                    for(int i = 0; i < resultCount; i++){
                                        saveArr[i] = searchResults[i];
                                    }
                                    currentList = saveArr;
                                    updateMusicPanel(currentList, resultCount, contentPanel, searchResultsIndex);
                                }
                            }
                        });
                        setBackground(Color.BLACK);
                        setBounds(10, 10, 380, 30);
                        setLayout(null);
                    }
                }


                contentPanel.setPreferredSize(new Dimension(370, songs.length * 45));
                JScrollPane scrollPane = new JScrollPane(contentPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.setBounds(0, 35, 380, 265);
                RecommendedSong.add(scrollPane);


                RecommendedSong.setBounds(10, 45, 380, 300);
                add(new Searchbar());
                add(RecommendedSong);
            }
        }









        // 랭킹을 보여주는 패널 =======================================================================================================
        class RankingPanel extends JPanel {
            RankingPanel() {

                setBackground(Color.lightGray);  
                setLayout(null);


                JPanel recommendedSongPanel = new JPanel();
                recommendedSongPanel.setBackground(Color.GRAY);
                recommendedSongPanel.setBounds(10, 45, 380, 300); 
                recommendedSongPanel.setLayout(null);

                // 제목 라벨 =======================================================================================================
                JLabel rankingLabel = new JLabel("🎵 현재 인기곡 🎵");
                rankingLabel.setHorizontalAlignment(JLabel.CENTER);
                rankingLabel.setBackground(Color.lightGray);
                rankingLabel.setBounds(5, 5, 370, 25);
                rankingLabel.setOpaque(true);
                recommendedSongPanel.add(rankingLabel);

                JPanel contentPanel = new JPanel();
                contentPanel.setLayout(null);
                contentPanel.setBackground(Color.GRAY);
                contentPanel.setPreferredSize(new Dimension(370, 7 * 45));  

                // 노래 정보 패널 배열 =======================================================================================================
                JPanel[] musicInfos = new JPanel[songs.length];
                for (int i = 0; i < songs.length; i++) {
                    musicInfos[i] = new JPanel();
                    musicInfos[i].setLayout(null);
                    musicInfos[i].setBackground(Color.LIGHT_GRAY);
                    musicInfos[i].setBounds(5, (i * 45), 370, 40);

                    // 순위 숫자 표시 (이미지 왼쪽에 배치)
                    JLabel rankLabel = new JLabel(String.valueOf(i + 1)); 
                    rankLabel.setBounds(5, 10, 30, 20); 
                    rankLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    musicInfos[i].add(rankLabel);

                    // 앨범 이미지
                    ImageIcon albumIcon = new ImageIcon(songs[i].imgPath);
                    Image albumImg = albumIcon.getImage();
                    Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                    ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
                    JLabel albumLabel = new JLabel(scaledAlbumIcon);
                    albumLabel.setBounds(40, 0, 40, 40);  
                    musicInfos[i].add(albumLabel);

                    // 노래 제목
                    JLabel titleLabel = new JLabel(songs[i].title);
                    titleLabel.setBounds(90, 4, 310, 15);  
                    musicInfos[i].add(titleLabel);

                    // 가수 이름
                    JLabel artistLabel = new JLabel(songs[i].artist);
                    artistLabel.setBounds(90, 23, 310, 13);  
                    musicInfos[i].add(artistLabel);

                    final int index1 = i;
                    musicInfos[i].addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if(musicPlay){
                                clip.close();
                            }
                            currentList = songs;
                            currentListIndex = index1;
                            mainFrame.setVisible(false);
                            new SongDetailFrame(mainFrame, miniPlayerBar);
                        }
                    });


                    contentPanel.add(musicInfos[i]);
                }

                // JScrollPane 설정 =======================================================================================================
                JScrollPane scrollPane = new JScrollPane(contentPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.setBounds(0, 35, 380, 265);  
                recommendedSongPanel.add(scrollPane);

                add(recommendedSongPanel); 
            }
        }


        // 플레이리스트를 보여주는 패널 =======================================================================================================
        class PlaylistPanel extends JPanel {
            PlaylistPanel() {
                setBackground(Color.lightGray);
                setLayout(new BorderLayout()); // 바탕패널의 배치관리자는 BorderLayout

                // 플레이리스트를 보여주는 패널
                JPanel playlistContainer = new JPanel();
                playlistContainer.setBackground(Color.GRAY);
                playlistContainer.setLayout(null);

                //
                JLabel playlistLabel = new JLabel("🎵 내 플레이리스트 🎵");
                playlistLabel.setHorizontalAlignment(JLabel.CENTER);
                playlistLabel.setBackground(Color.LIGHT_GRAY);
                playlistLabel.setOpaque(true);
                playlistLabel.setBounds(5, 5, 370, 25);
                playlistContainer.add(playlistLabel);

                JPanel imagePanel = new JPanel();
                imagePanel.setLayout(new GridLayout(2, 3, 5, 10));
                imagePanel.setBackground(Color.lightGray);
                imagePanel.setBounds(5, 35, 380, 220);

                String[] imagePaths = {
                    "src/test/img/stay this way.jpg",
                    "src/test/img/feelgood.jpg",
                    "src/test/img/like better.jpg",
                    "src/test/img/airplane mode.jpg",
                    "src/test/img/attitude.jpg",
                    "src/test/img/DM.jpg"
                };

                for (int i = 0; i < 6; i++) {
                    ImageIcon albumIcon = new ImageIcon(imagePaths[i]);
                    Image albumImg = albumIcon.getImage();
                    Image scaledAlbumImg = albumImg.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);

                    JLabel albumImageLabel = new JLabel(scaledAlbumIcon);
                    albumImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

                    final int index = i;
                    albumImageLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            Song song = songs[index];
                            if(musicPlay){
                                clip.close();
                            }
                            currentList = songs;
                            currentListIndex = index;
                            new SongDetailFrame(mainFrame,miniPlayerBar );
                            mainFrame.setVisible(false);
                        }
                    });

                    imagePanel.add(albumImageLabel);
                }

                playlistContainer.add(imagePanel);

                JPanel contentPanel = new JPanel();
                contentPanel.setLayout(null);
                contentPanel.setBackground(Color.GRAY);
                contentPanel.setPreferredSize(new Dimension(370, 7 * 45));

                JPanel[] songPanels = new JPanel[songs.length];
                for (int i = 0; i < songs.length; i++) {
                    songPanels[i] = new JPanel();
                    songPanels[i].setLayout(null);
                    songPanels[i].setBackground(Color.LIGHT_GRAY);
                    songPanels[i].setBounds(5, (i * 45), 370, 40);

                    ImageIcon albumIcon = new ImageIcon(songs[i].imgPath);
                    Image albumImg = albumIcon.getImage();
                    Image scaledAlbumImg = albumImg.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                    ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);
                    JLabel albumLabel = new JLabel(scaledAlbumIcon);
                    albumLabel.setBounds(5, 0, 40, 40);
                    songPanels[i].add(albumLabel);

                    JLabel titleLabel = new JLabel(songs[i].title);
                    titleLabel.setBounds(50, 4, 310, 15);
                    songPanels[i].add(titleLabel);

                    JLabel artistLabel = new JLabel(songs[i].artist);
                    artistLabel.setBounds(50, 23, 310, 13);
                    songPanels[i].add(artistLabel);

                    final int index = i;
                    songPanels[i].addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if(musicPlay){
                                clip.close();
                            }
                            currentList = songs;
                            currentListIndex = index;
                            mainFrame.setVisible(false);
                            new SongDetailFrame(mainFrame, miniPlayerBar);
                        }
                    });

                    contentPanel.add(songPanels[i]);
                }

                JScrollPane scrollPane = new JScrollPane(contentPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                scrollPane.setBounds(0, 260, 380, 265);
                playlistContainer.add(scrollPane);

                add(playlistContainer, BorderLayout.CENTER);
            }
        }



        // 마이페이지 패널 =======================================================================================================
        class MyPagePanel extends JPanel {
            MyPagePanel() {
                setBackground(Color.lightGray);
                setLayout(new BorderLayout());


                JPanel imagePanel = new JPanel();
                imagePanel.setLayout(new GridLayout(2, 3, 5, 10));
                imagePanel.setBackground(Color.lightGray);

                String[] imagePaths = {
                    "src/test/img/stay this way.jpg",
                    "src/test/img/feelgood.jpg",
                    "src/test/img/like better.jpg",
                    "src/test/img/airplane mode.jpg",
                    "src/test/img/attitude.jpg",
                    "src/test/img/DM.jpg"
                };


                for (int i = 0; i < 6; i++) { ImageIcon albumIcon = new ImageIcon(imagePaths[i]);
                    Image albumImg = albumIcon.getImage();
                    Image scaledAlbumImg = albumImg.getScaledInstance(100, 100, Image.SCALE_SMOOTH);                     ImageIcon scaledAlbumIcon = new ImageIcon(scaledAlbumImg);

                    // JLabel을 사용하여 이미지를 표시
                    JLabel albumImageLabel = new JLabel(scaledAlbumIcon);
                    albumImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

                    // 이미지 클릭 이벤트 추가
                    final int index = i;
                    albumImageLabel.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if(musicPlay){
                                clip.close();
                            }
                            currentList = songs;
                            currentListIndex = index;
                            new SongDetailFrame(mainFrame, miniPlayerBar);
                            mainFrame.setVisible(false);
                        }
                    });

                    imagePanel.add(albumImageLabel);
                }

                add(imagePanel, BorderLayout.NORTH);

                JPanel settingsPanel = new JPanel();
                settingsPanel.setLayout(new GridLayout(2, 1, 5, 5));
                settingsPanel.setBackground(Color.lightGray);

                // 테마 변경 버튼
                JButton changeThemeButton = new JButton("화이트/다크모드");
                changeThemeButton.setBackground(Color.DARK_GRAY);
                changeThemeButton.setForeground(Color.WHITE);
                settingsPanel.add(changeThemeButton);

                // 앱 종료 버튼
                JButton exitButton = new JButton("종료");
                exitButton.setBackground(Color.RED);
                exitButton.setForeground(Color.WHITE);
                settingsPanel.add(exitButton);

                add(settingsPanel, BorderLayout.SOUTH);


            }
        }

        // 탭을 만들기 위해 JTabbedPane 사용
        JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.LEFT);
            tabbedPane.addChangeListener(new ChangeListener() {
                @Override
                public void stateChanged(ChangeEvent e) {
                    int i = tabbedPane.getSelectedIndex();
                    switch (i){
                        case 0 :
                            miniPlayerBar.setVisible(true);
                            miniPlayerBar.setBounds(105,355, 380,50); break;
                        case 1 :
                            miniPlayerBar.setVisible(true);
                            miniPlayerBar.setBounds(105,355,380,50); break;
                        case 2 : miniPlayerBar.setVisible(false); break;
                        case 3 : miniPlayerBar.setVisible(false); break;
                    }
                }
            });

        //메인 화면
        JPanel mainPanelTab = new JPanel();
        mainPanelTab.setLayout(new BorderLayout());
        mainPanelTab.add(new MainPanel(), BorderLayout.CENTER);
        tabbedPane.addTab("메인", mainPanelTab);

        // 랭킹 화면
        JPanel rankingPanelTab = new JPanel();
        rankingPanelTab.setLayout(new BorderLayout());
        rankingPanelTab.add(new RankingPanel(), BorderLayout.CENTER);
        tabbedPane.addTab("랭킹", rankingPanelTab);

        // 플레이리스트
        JPanel playlistPanelTab = new JPanel();
        playlistPanelTab.setLayout(new BorderLayout());
        playlistPanelTab.add(new PlaylistPanel(), BorderLayout.CENTER);
        tabbedPane.addTab("플레이리스트", playlistPanelTab);

        //마이 페이지
        JPanel myPagePanelTab = new JPanel();
        myPagePanelTab.setLayout(new BorderLayout());
        myPagePanelTab.add(new MyPagePanel(), BorderLayout.CENTER);
        tabbedPane.addTab("마이페이지", myPagePanelTab);

        // 탭을 왼쪽에 배치
        add(tabbedPane, BorderLayout.CENTER);

        // 프레임 설정
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new mainFrame();
    }
}
