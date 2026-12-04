/*
  This file is part of Subsonic.
	Subsonic is free software: you can redistribute it and/or modify
	it under the terms of the GNU General Public License as published by
	the Free Software Foundation, either version 3 of the License, or
	(at your option) any later version.
	Subsonic is distributed in the hope that it will be useful,
	but WITHOUT ANY WARRANTY; without even the implied warranty of
	MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
	GNU General Public License for more details.
	You should have received a copy of the GNU General Public License
	along with Subsonic. If not, see <http://www.gnu.org/licenses/>.
	Copyright 2015 (C) Scott Jackson
*/

package github.paroj.dsub2000.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.appcompat.widget.PopupMenu;

import java.util.List;

import github.paroj.dsub2000.R;
import github.paroj.dsub2000.domain.MusicFolder;
import github.paroj.dsub2000.util.Util;
import github.paroj.dsub2000.view.AlbumListCountView;
import github.paroj.dsub2000.view.BasicListView;
import github.paroj.dsub2000.view.MainHeaderView;
import github.paroj.dsub2000.view.UpdateView;

public class MainAdapter extends SectionAdapter<Integer> {
	public static final int VIEW_TYPE_ALBUM_LIST = 1;
	public static final int VIEW_TYPE_ALBUM_COUNT_LIST = 2;

	public interface OnControlsChanged {
		/** @param musicFolder the folder to limit the lists to, null for all folders */
		void onMusicFolderChanged(MusicFolder musicFolder);
	}

	private final List<MusicFolder> musicFolders;
	private final MusicFolder selectedFolder;
	private final OnControlsChanged onControlsChanged;

	/**
	 * @param musicFolders the folders to choose from, null to hide the folder choice
	 * @param selectedFolder the folder the lists are limited to, null for all folders
	 */
	public MainAdapter(Context context, List<String> headers, List<List<Integer>> sections, OnItemClickedListener onItemClickedListener,
					   List<MusicFolder> musicFolders, MusicFolder selectedFolder, OnControlsChanged onControlsChanged) {
		super(context, headers, sections);
		this.onItemClickedListener = onItemClickedListener;
		this.musicFolders = musicFolders;
		this.selectedFolder = selectedFolder;
		this.onControlsChanged = onControlsChanged;
	}

	@Override
	public UpdateView.UpdateViewHolder onCreateSectionViewHolder(ViewGroup parent, int viewType) {
		UpdateView updateView;
		if(viewType == VIEW_TYPE_ALBUM_LIST) {
			updateView = new BasicListView(context);
		} else  {
			updateView = new AlbumListCountView(context);
		}

		return new UpdateView.UpdateViewHolder(updateView);
	}

	@Override
	public void onBindViewHolder(UpdateView.UpdateViewHolder holder, Integer item, int viewType) {
		UpdateView view = holder.getUpdateView();

		if(viewType == VIEW_TYPE_ALBUM_LIST) {
			view.setObject(context.getResources().getString(item));
		} else {
			view.setObject(item);
		}
	}

	@Override
	public int getItemViewType(Integer item) {
		if(item == R.string.main_albums_newest) {
			return VIEW_TYPE_ALBUM_COUNT_LIST;
		} else {
			return VIEW_TYPE_ALBUM_LIST;
		}
	}

	@Override
	public UpdateView.UpdateViewHolder onCreateHeaderHolder(ViewGroup parent) {
		return new UpdateView.UpdateViewHolder(new MainHeaderView(context));
	}

	@Override
	public void onBindHeaderHolder(UpdateView.UpdateViewHolder holder, String header, int sectionIndex) {
		View view = holder.getUpdateView();
		Button folder = view.findViewById(R.id.item_folder);

		String display;
		if("albums".equals(header)) {
			display = context.getResources().getString(R.string.main_albums_title);
			bindFolderButton(folder);
		} else if("songs".equals(header)) {
			display = context.getResources().getString(R.string.search_songs);
			folder.setVisibility(View.GONE);
		} else {
			display = header;
			folder.setVisibility(View.GONE);
		}

		holder.getUpdateView().setObject(display);
	}

	private void bindFolderButton(Button folder) {
		if(musicFolders == null) {
			folder.setVisibility(View.GONE);
			return;
		}

		folder.setVisibility(View.VISIBLE);
		folder.setText(selectedFolder == null ? context.getString(R.string.select_artist_all_folders) : selectedFolder.getName());
		folder.setOnClickListener(v -> {
			PopupMenu popup = new PopupMenu(context, folder);
			popup.getMenu().add(0, 0, 0, R.string.select_artist_all_folders);
			for(int i = 0; i < musicFolders.size(); i++) {
				popup.getMenu().add(0, i + 1, i + 1, musicFolders.get(i).getName());
			}
			popup.setOnMenuItemClickListener(item -> {
				int index = item.getItemId() - 1;
				MusicFolder chosen = index < 0 ? null : musicFolders.get(index);
				if(!Util.equals(chosen == null ? null : chosen.getId(), selectedFolder == null ? null : selectedFolder.getId())) {
					onControlsChanged.onMusicFolderChanged(chosen);
				}
				return true;
			});
			popup.show();
		});
	}
}
