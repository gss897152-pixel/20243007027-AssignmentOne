package com.example.assignmentone;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class DetailActivity extends AppCompatActivity {

    @Override
    @SuppressLint("DiscouragedApi")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        // Apply the current system bar insets instead of fixed padding.
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(true);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(true);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // One index selects the corresponding entries in each array.
        String[] titles = getResources().getStringArray(R.array.string_array_titles);
        String[] contents = getResources().getStringArray(R.array.string_array_content);
        String[] images = getResources().getStringArray(R.array.string_array_images);
        String[] topics = getResources().getStringArray(R.array.string_array_topics);
        // Missing or invalid extras stay within the available topics.
        int topicIndex = Math.max(0, Math.min(images.length - 1,
                getIntent().getIntExtra(MainActivity.EXTRA_TOPIC_INDEX, 0)));

        TextView topic = findViewById(R.id.detail_topic);
        TextView title = findViewById(R.id.detail_title);
        TextView content = findViewById(R.id.detail_content);
        ImageView image = findViewById(R.id.detail_image);
        topic.setText(topics[topicIndex]);
        title.setText(titles[topicIndex]);
        content.setText(contents[topicIndex]);
        // The supplied array stores drawable names with surrounding whitespace.
        int imageId = getResources().getIdentifier(images[topicIndex].trim(),
                "drawable", getPackageName());
        image.setImageResource(imageId);
    }
}
