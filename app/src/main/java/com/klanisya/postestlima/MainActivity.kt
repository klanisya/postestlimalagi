package com.klanisya.postestlima

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.klanisya.postestlima.databinding.ActivityMainBinding
import com.klanisya.postestlima.databinding.DialogAddPostBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storyAdapter: StoryAdapter
    private lateinit var feedAdapter: FeedAdapter

    private val stories = mutableListOf<Story>()
    private val posts = mutableListOf<Post>()


    private val defaultAvatars = listOf(
        R.drawable.cry,
        R.drawable.hamster,
        R.drawable.babyone,
        R.drawable.pink,
        R.drawable.wle
    )


    private val userProfileMap = mutableMapOf<String, Int>()

    private fun pickRandomAvatar(): Int = defaultAvatars.random()


    private var tempImageUri: Uri? = null
    private lateinit var dialogBinding: DialogAddPostBinding
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            tempImageUri = uri
            dialogBinding.ivPreview.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        userProfileMap["Marveile"] = pickRandomAvatar()
        userProfileMap["Dyandra"] = pickRandomAvatar()
        userProfileMap["Klanisya"] = pickRandomAvatar()
        userProfileMap["Rafi"] = pickRandomAvatar()
        userProfileMap["Nanta"] = pickRandomAvatar()

        stories.addAll(
            listOf(
                Story("Marveile", userProfileMap["Marveile"] ?: R.drawable.ic_launcher_foreground),
                Story("Dyandra", userProfileMap["Dyandra"] ?: R.drawable.ic_launcher_foreground),
                Story("Klanisya", userProfileMap["Klanisya"] ?: R.drawable.ic_launcher_foreground),
                Story("Rafi", userProfileMap["Rafi"] ?: R.drawable.ic_launcher_foreground),
                Story("Nanta", userProfileMap["Nanta"] ?: R.drawable.ic_launcher_foreground)
            )
        )


        posts.addAll(
            listOf(
                Post("Marveile", userProfileMap["Marveile"] ?: R.drawable.ic_launcher_foreground, postImageRes = R.drawable.lotso, caption = "i bring the bloom yeay"),
                Post("Dyandra", userProfileMap["Dyandra"] ?: R.drawable.ic_launcher_foreground, postImageRes = R.drawable.babytwo, caption = "just on energy saving mode LOL"),
                Post("Klanisya", userProfileMap["Klanisya"] ?: R.drawable.ic_launcher_foreground, postImageRes = R.drawable.marsha, caption = "no filter just chaos"),
                Post("Rafi", userProfileMap["Rafi"] ?: R.drawable.ic_launcher_foreground, postImageRes = R.drawable.merah, caption = "i came, i saw, i made it awkward"),
                Post("Nanta", userProfileMap["Nanta"] ?: R.drawable.ic_launcher_foreground, postImageRes = R.drawable.babyfive, caption = "matcha made me do it")
            )
        )



        storyAdapter = StoryAdapter(stories)
        feedAdapter = FeedAdapter(posts)

        binding.rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter

        binding.rvFeed.layoutManager = LinearLayoutManager(this)
        binding.rvFeed.adapter = feedAdapter


        binding.fabAdd.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        tempImageUri = null
        dialogBinding.ivPreview.setImageDrawable(null)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Tambah Postingan")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { d, _ ->
                val username = dialogBinding.etUsername.text.toString().trim()
                val caption = dialogBinding.etCaption.text.toString().trim()

                if (username.isNotEmpty() && caption.isNotEmpty()) {

                    val profileImage = userProfileMap.getOrPut(username) { pickRandomAvatar() }

                    val newPost = Post(
                        username,
                        profileImage,
                        postImageRes = R.drawable.ic_launcher_background,
                        postImageUri = tempImageUri,
                        caption
                    )

                    posts.add(0, newPost)
                    feedAdapter.notifyItemInserted(0)


                    if (stories.none { it.name == username }) {
                        stories.add(Story(username, profileImage))
                        storyAdapter.notifyItemInserted(stories.size - 1)
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .create()

        dialog.show()

        dialogBinding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }
}
