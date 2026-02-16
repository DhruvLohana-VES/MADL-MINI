package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private ArrayList<Task> taskList;

    public TaskAdapter(ArrayList<Task> taskList) {
        this.taskList = taskList;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvDate.setText(task.getDate());

        // Priority Visuals
        if ("High".equals(task.getPriority())) {
            holder.tvTitle.setTextColor(android.graphics.Color.RED);
            holder.tvPriority.setText("🔴"); // Or any icon
        } else {
            holder.tvTitle.setTextColor(android.graphics.Color.BLACK);
            holder.tvPriority.setText("🟢");
        }

        // Completion Visuals
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Long Press -> Task Options
        holder.itemView.setOnLongClickListener(v -> {
            android.content.Context context = v.getContext();
            android.widget.Toast.makeText(context, "Task Options Opened", android.widget.Toast.LENGTH_SHORT).show();

            com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog = new com.google.android.material.bottomsheet.BottomSheetDialog(context);
            View sheetView = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_task_options, null);
            bottomSheetDialog.setContentView(sheetView);

            sheetView.findViewById(R.id.btnEdit).setOnClickListener(view -> {
                bottomSheetDialog.dismiss();
                android.widget.Toast.makeText(context, "Edit Selected", android.widget.Toast.LENGTH_SHORT).show();
            });

            sheetView.findViewById(R.id.btnDelete).setOnClickListener(view -> {
                taskList.remove(position);
                notifyItemRemoved(position);
                bottomSheetDialog.dismiss();
                android.widget.Toast.makeText(context, "Task Deleted", android.widget.Toast.LENGTH_SHORT).show();
            });

            sheetView.findViewById(R.id.btnMarkDone).setOnClickListener(view -> {
                Task currentTask = taskList.get(position);
                currentTask.setCompleted(true);
                notifyItemChanged(position);
                bottomSheetDialog.dismiss();
                android.widget.Toast.makeText(context, "Marked as Done", android.widget.Toast.LENGTH_SHORT).show();
            });

            bottomSheetDialog.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDate, tvPriority;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            tvDate = itemView.findViewById(R.id.tvTaskDateTime);
            tvPriority = itemView.findViewById(R.id.tvPriority);
        }
    }
}
