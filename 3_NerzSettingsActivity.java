package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.telegram.messenger.NerzConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

public class NerzSettingsActivity extends BaseFragment {
    private RecyclerListView listView;
    private int rowCount;
    private int ghostHeaderRow, ghostMasterRow, hideOnlineRow, hideReadRow, hideStoriesRow, hideChannelViewsRow, hideTypingRow;
    private int bulldozerHeaderRow, bulldozerEnableRow;
    private int profileHeaderRow, profileBlurRow, profileBadgeRow;

    @Override
    public boolean onFragmentCreate() {
        super.onFragmentCreate();
        rowCount = 0;
        ghostHeaderRow = rowCount++;
        ghostMasterRow = rowCount++;
        hideOnlineRow = rowCount++;
        hideReadRow = rowCount++;
        hideStoriesRow = rowCount++;
        hideChannelViewsRow = rowCount++;
        hideTypingRow = rowCount++;
        bulldozerHeaderRow = rowCount++;
        bulldozerEnableRow = rowCount++;
        profileHeaderRow = rowCount++;
        profileBlurRow = rowCount++;
        profileBadgeRow = rowCount++;
        return true;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("Настройки Nerzgram");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) finishFragment();
            }
        });

        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setAdapter(new ListAdapter(context));
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView.setOnItemClickListener((view, position) -> {
            if (!(view instanceof TextCheckCell)) return;
            TextCheckCell cell = (TextCheckCell) view;
            boolean nextState = !cell.isChecked();

            if (position == ghostMasterRow) NerzConfig.toggle("ghostMode", nextState);
            else if (position == hideOnlineRow) NerzConfig.toggle("hideOnline", nextState);
            else if (position == hideReadRow) NerzConfig.toggle("hideReadMessages", nextState);
            else if (position == hideStoriesRow) NerzConfig.toggle("hideStoryViews", nextState);
            else if (position == hideChannelViewsRow) NerzConfig.toggle("hideChannelViews", nextState);
            else if (position == hideTypingRow) NerzConfig.toggle("hideTyping", nextState);
            else if (position == bulldozerEnableRow) NerzConfig.toggle("bulldozerEnabled", nextState);
            else if (position == profileBlurRow) NerzConfig.toggle("profileBlurAvatar", nextState);
            else if (position == profileBadgeRow) NerzConfig.toggle("profileCustomBadge", nextState);

            cell.setChecked(nextState);
        });

        return fragmentView;
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context mContext;
        public ListAdapter(Context context) { mContext = context; }

        @Override
        public int getItemCount() { return rowCount; }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == 1;
        }

        @Override
        public int getItemViewType(int position) {
            return (position == ghostHeaderRow || position == bulldozerHeaderRow || position == profileHeaderRow) ? 0 : 1;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = (viewType == 0) ? new HeaderCell(mContext) : new TextCheckCell(mContext);
            view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder.getItemViewType() == 0) {
                HeaderCell header = (HeaderCell) holder.itemView;
                if (position == ghostHeaderRow) header.setText("Режим призрака (Тотальная невидимка)");
                else if (position == bulldozerHeaderRow) header.setText("Бульдозер (Очистка своих сообщений)");
                else header.setText("Кастомный профиль");
            } else {
                TextCheckCell cell = (TextCheckCell) holder.itemView;
                if (position == ghostMasterRow) cell.setTextAndCheck("Включить Режим призрака", NerzConfig.ghostMode, true);
                else if (position == hideOnlineRow) cell.setTextAndCheck("Скрывать статус «В сети»", NerzConfig.hideOnline, true);
                else if (position == hideReadRow) cell.setTextAndCheck("Не читать сообщения (без галочек)", NerzConfig.hideReadMessages, true);
                else if (position == hideStoriesRow) cell.setTextAndCheck("Анонимный просмотр историй", NerzConfig.hideStoryViews, true);
                else if (position == hideChannelViewsRow) cell.setTextAndCheck("Скрывать просмотры в каналах", NerzConfig.hideChannelViews, true);
                else if (position == hideTypingRow) cell.setTextAndCheck("Скрывать «Печатает...»", NerzConfig.hideTyping, false);
                else if (position == bulldozerEnableRow) cell.setTextAndCheck("Кнопка Бульдозера в меню чата", NerzConfig.bulldozerEnabled, false);
                else if (position == profileBlurRow) cell.setTextAndCheck("Размытый фон аватарки в профиле", NerzConfig.profileBlurAvatar, true);
                else if (position == profileBadgeRow) cell.setTextAndCheck("Кастомный бейдж Nerzgram у имени", NerzConfig.profileCustomBadge, false);
            }
        }
    }
}
