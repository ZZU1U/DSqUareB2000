package github.paroj.dsub2000.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.TextView;

import github.paroj.dsub2000.R;

/**
 * Header of the Albums and Songs sections on the overview page. It shows the
 * section title and, on the Albums section, the folder picker.
 */
public class MainHeaderView extends UpdateView<String> {
	private final TextView titleView;

	public MainHeaderView(Context context) {
		super(context, false);
		LayoutInflater.from(context).inflate(R.layout.album_list_header, this, true);

		titleView = findViewById(R.id.item_name);
	}

	@Override
	protected void setObjectImpl(String header) {
		titleView.setText(header);
	}
}
