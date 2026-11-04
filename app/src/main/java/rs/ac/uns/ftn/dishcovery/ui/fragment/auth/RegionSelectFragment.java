package rs.ac.uns.ftn.dishcovery.ui.fragment.auth;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import rs.ac.uns.ftn.dishcovery.R;

public class RegionSelectFragment extends Fragment {
    public RegionSelectFragment() {
        super(R.layout.fragment_region_select);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        MaterialToolbar toolbar = view.findViewById(R.id.backToolbar);

        toolbar.setNavigationOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp()
        );

        LinearProgressIndicator stepTwo = view.findViewById(R.id.stepTwo);
        stepTwo.setProgressCompat(100, true);
    }
}
