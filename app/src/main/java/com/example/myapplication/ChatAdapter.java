package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> messageList = new ArrayList<>();
    private String currentUserId;
    private OnMessageInteractionListener listener;
    private boolean isAdmin = false;

    /**
     * Callback interface designed to handle user interactions on individual chat messages.
     */
    public interface OnMessageInteractionListener {
        /**
         * Invoked when the user clicks the "Like" button on a chat message.
         * @param message The chat message object containing details about the message being liked.
         */
        void onLikeClicked(ChatMessage message);

        /**
         * Invoked when the user clicks the "Dislike" button on a chat message.
         * @param message The chat message object containing details about the message being disliked.
         */
        void onDislikeClicked(ChatMessage message);

        /**
         * Invoked when an administrator clicks the "Delete" button to remove a comment.
         * @param message The chat message object to be removed from the system.
         */
        void onDeleteClicked(ChatMessage message);
    }

    /**
     * Constructor to initialize the ChatAdapter with current user context and interaction callback listener.
     * @param currentUserId The unique Firebase user ID of the currently logged-in user.
     * @param listener The callback listener implementation handling click events for like, dislike, and delete.
     */
    public ChatAdapter(String currentUserId, OnMessageInteractionListener listener) {
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    /**
     * Sets or updates the administration privileges of the current user for this list view.
     * @param isAdmin True if the current user is an admin and should see delete options; false otherwise.
     */
    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
        notifyDataSetChanged();
    }

    /**
     * Updates the dataset of the adapter with a fresh list of messages and triggers a UI update.
     * @param messages A list of all ChatMessage objects loaded from Firestore.
     */
    public void setMessages(List<ChatMessage> messages) {
        this.messageList = messages;
        notifyDataSetChanged();
    }

    /**
     * Creates and inflates a new ChatViewHolder to represent an individual message row item.
     * @param parent The parent ViewGroup into which the new View will be added.
     * @param viewType The view type of the new View (unused, as all rows use the same layout).
     * @return A newly created ChatViewHolder housing the message item layout.
     */
    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    /**
     * Binds message data to a ViewHolder at a specified index in the list, setting text, likes, and visibility of elements.
     * @param holder The ChatViewHolder instance holding references to the layout elements.
     * @param position The position of the message in the list.
     */
    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);

        holder.tvSenderName.setText(message.getSenderName());
        holder.tvMessageText.setText(message.getText());

        int likes = message.getLikedBy() != null ? message.getLikedBy().size() : 0;
        int dislikes = message.getDislikedBy() != null ? message.getDislikedBy().size() : 0;

        holder.tvLikeCount.setText(String.valueOf(likes));
        holder.tvDislikeCount.setText(String.valueOf(dislikes));

        // Highlight if current user liked/disliked
        boolean hasLiked = message.getLikedBy() != null && message.getLikedBy().contains(currentUserId);
        boolean hasDisliked = message.getDislikedBy() != null && message.getDislikedBy().contains(currentUserId);

        holder.btnLike.setAlpha(hasLiked ? 1.0f : 0.5f);
        holder.btnDislike.setAlpha(hasDisliked ? 1.0f : 0.5f);

        // Control the visibility of the delete button based on Admin privilege
        holder.btnDelete.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        holder.btnLike.setOnClickListener(v -> {
            if (listener != null) listener.onLikeClicked(message);
        });

        holder.btnDislike.setOnClickListener(v -> {
            if (listener != null) listener.onDislikeClicked(message);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClicked(message);
        });
    }

    /**
     * Obtains the total number of chat messages currently populated inside this adapter.
     * @return The integer count of the message dataset.
     */
    @Override
    public int getItemCount() {
        return messageList.size();
    }

    /**
     * Static ViewHolder class designed to cache UI widgets of each chat message row, improving scrolling performance.
     */
    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSenderName, tvMessageText, tvLikeCount, tvDislikeCount;
        ImageButton btnLike, btnDislike, btnDelete;

        /**
         * Constructor binding each view widget within a message row item using its unique Android ID.
         * @param itemView The parent View object representing a single message card item.
         */
        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSenderName = itemView.findViewById(R.id.tvSenderName);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            tvDislikeCount = itemView.findViewById(R.id.tvDislikeCount);
            btnLike = itemView.findViewById(R.id.btnLike);
            btnDislike = itemView.findViewById(R.id.btnDislike);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
