// Project: ABC with Laddoo
// Files included below. Copy each file into an Android Studio project with the same paths.

/* ------------------------------------------------------------
   File: app/build.gradle (module)
------------------------------------------------------------ */
// Place inside your Android app module's build.gradle

plugins {
    id 'com.android.application'
    id 'kotlin-android'
}

android {
    namespace 'com.example.abcwithladdoo'
    compileSdk 34

    defaultConfig {
        applicationId "com.example.abcwithladdoo"
        minSdk 21
        targetSdk 34
        versionCode 1
        versionName "1.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = '17'
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.10.1'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.9.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.viewpager2:viewpager2:1.1.0'
    implementation 'androidx.fragment:fragment-ktx:1.6.1'
}


/* ------------------------------------------------------------
   File: app/src/main/AndroidManifest.xml
------------------------------------------------------------ */
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.abcwithladdoo">

    <application
        android:allowBackup="true"
        android:label="ABC with Laddoo"
        android:icon="@mipmap/ic_launcher"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.ABCWithLaddoo">
        <activity android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>


/* ------------------------------------------------------------
   File: app/src/main/java/com/example/abcwithladdoo/MainActivity.kt
------------------------------------------------------------ */
package com.example.abcwithladdoo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class MainActivity : AppCompatActivity() {
    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewPager = findViewById(R.id.viewPager)
        val letters = ('A'..'Z').map { it.toString() }
        viewPager.adapter = LetterPagerAdapter(this, letters)
    }
}


/* ------------------------------------------------------------
   File: app/src/main/java/com/example/abcwithladdoo/LetterPagerAdapter.kt
------------------------------------------------------------ */
package com.example.abcwithladdoo

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class LetterPagerAdapter(fa: FragmentActivity, private val letters: List<String>) : FragmentStateAdapter(fa) {
    override fun getItemCount(): Int = letters.size
    override fun createFragment(position: Int): Fragment {
        val fragment = LetterFragment()
        fragment.arguments = LetterFragment.createArgs(position)
        return fragment
    }
}


/* ------------------------------------------------------------
   File: app/src/main/java/com/example/abcwithladdoo/LetterFragment.kt
------------------------------------------------------------ */
package com.example.abcwithladdoo

import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2

class LetterFragment : Fragment() {
    private var index: Int = 0
    private var mediaPlayer: MediaPlayer? = null

    companion object {
        private const val ARG_INDEX = "arg_index"
        fun createArgs(index: Int): Bundle {
            val b = Bundle()
            b.putInt(ARG_INDEX, index)
            return b
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        index = arguments?.getInt(ARG_INDEX) ?: 0
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_letter, container, false)

        val tvLetter = view.findViewById<TextView>(R.id.tvLetter)
        val ivImage = view.findViewById<ImageView>(R.id.ivImage)
        val btnPlay = view.findViewById<Button>(R.id.btnPlay)
        val btnNext = view.findViewById<Button>(R.id.btnNext)

        val letter = ('A' + index)
        tvLetter.text = letter.toString()

        // Load drawable named letter_a, letter_b ... (lowercase)
        val drawableName = "letter_${letter.toLowerCase()}"
        val drawableId = resources.getIdentifier(drawableName, "drawable", requireContext().packageName)
        if (drawableId != 0) {
            ivImage.setImageResource(drawableId)
        } else {
            // placeholder if image missing
            ivImage.setImageResource(R.drawable.ic_placeholder)
        }

        // Load raw sound named a.mp3, b.mp3 ... (lowercase, without extension)
        val soundName = letter.toString().toLowerCase()
        val rawId = resources.getIdentifier(soundName, "raw", requireContext().packageName)

        btnPlay.setOnClickListener {
            playSound(rawId)
        }

        btnNext.setOnClickListener {
            // find ViewPager and move to next
            (activity?.findViewById<ViewPager2>(R.id.viewPager))?.let { vp ->
                if (vp.currentItem < vp.adapter!!.itemCount - 1) vp.currentItem = vp.currentItem + 1
            }
        }

        // Auto play sound on open
        if (rawId != 0) playSound(rawId)

        return view
    }

    private fun playSound(rawId: Int) {
        mediaPlayer?.release()
        mediaPlayer = null
        if (rawId == 0) return
        mediaPlayer = MediaPlayer.create(requireContext(), rawId)
        mediaPlayer?.start()
    }

    override fun onPause() {
        super.onPause()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}


/* ------------------------------------------------------------
   File: app/src/main/res/layout/activity_main.xml
------------------------------------------------------------ */
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <androidx.viewpager2.widget.ViewPager2
        android:id="@+id/viewPager"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>


/* ------------------------------------------------------------
   File: app/src/main/res/layout/fragment_letter.xml
------------------------------------------------------------ */
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:padding="24dp">

    <TextView
        android:id="@+id/tvLetter"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:textSize="96sp"
        android:textStyle="bold"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:layout_marginTop="8dp"
        android:text="A" />

    <ImageView
        android:id="@+id/ivImage"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:adjustViewBounds="true"
        app:layout_constraintTop_toBottomOf="@id/tvLetter"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintBottom_toTopOf="@+id/controls"
        android:scaleType="centerInside"
         />

    <LinearLayout
        android:id="@+id/controls"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        android:gravity="center"
        android:layout_marginBottom="16dp">

        <Button
            android:id="@+id/btnPlay"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Play" />

        <Space
            android:layout_width="24dp"
            android:layout_height="wrap_content" />

        <Button
            android:id="@+id/btnNext"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Next" />
    </LinearLayout>

</androidx.constraintlayout.widget.ConstraintLayout>


/* ------------------------------------------------------------
   File: app/src/main/res/drawable/ic_placeholder.xml
   (Simple vector placeholder; or replace with your own)
------------------------------------------------------------ */
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#CCCCCC"
        android:pathData="M12,2a10,10 0 1,0 10,10A10,10 0 0,0 12,2zM8,8h8v2H8V8zm0,4h8v2H8v-2z"/>
</vector>


/* ------------------------------------------------------------
   File: app/src/main/res/values/strings.xml
------------------------------------------------------------ */
<resources>
    <string name="app_name">ABC with Laddoo</string>
</resources>


/* ------------------------------------------------------------
   Assets / Resources you must add

   1) Images for each letter: place in res/drawable/
      - letter_a.png
      - letter_b.png
      ...
      - letter_z.png

      (Use lowercase names: letter_a, letter_b, ...)

   2) Sounds for each letter: place in res/raw/
      - a.mp3
      - b.mp3
      ...
      - z.mp3

   3) App icon & feature graphics: replace mipmap/ic_launcher etc.

   Naming conventions are important because the code uses getIdentifier(...)

------------------------------------------------------------ */


/* ------------------------------------------------------------
   Notes & Next Steps

   • Open Android Studio, create a new project (Empty Activity), then
     replace files above in the app module.

   • Add images (letter_a..letter_z) to res/drawable and audio files (a.mp3..z.mp3) to res/raw.

   • If you prefer vector images, use SVG converted to VectorDrawable.

   • Test on physical device or emulator (minSdk 21+ recommended).

   • After testing, build a release AAB and upload to Play Console.

   • Want me to generate:
       - image prompts for each letter (so you can create assets with AI), or
       - sample TTS audio text for each letter to generate audio files? 

   Tell me which and I'll provide them next.

------------------------------------------------------------ */
