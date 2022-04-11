package com.grofers.customerapp.ui.overlay

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.annotation.IntDef
import androidx.annotation.StyleRes
import com.grofers.customerapp.R
import com.grofers.customerapp.databinding.BlinkitNoContentViewBinding
import com.zomato.commons.helpers.ResourceUtils
import com.zomato.ui.atomiclib.data.interfaces.OnButtonClickListener
import com.zomato.ui.atomiclib.utils.INVALID_INT
import com.zomato.ui.atomiclib.utils.rv.ItemViewModelInterface


class NoContentView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @StyleRes defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), ItemViewModelInterface<NoContentViewData> {


    private val binding = BlinkitNoContentViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var noContentViewData = NoContentViewData()


    init {
        getStuffFromXml(attrs)
        populateNoContentView()
    }


    private fun populateNoContentView() {
        // var imageViewWidth = AtomicUiKit.getDimensionPixelOffset(R.dimen.no_content_view_drawable_width);
        when (noContentViewData.noContentViewType) {
            TYPE_NO_INTERNET -> {
                binding.ncvImage.setImageResource(R.drawable.emp_no_internet)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.emptycases_no_internet)
            }
            TYPE_NO_CONTENT -> {
                binding.ncvImage.setImageResource(R.drawable.emp_no_results)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.nothing_here)
                binding.ncvButton.visibility = View.GONE
            }
            TYPE_SOMETHING_WRONG -> {
                binding.ncvImage.setImageResource(R.drawable.emp_server_error)
                binding.ncvTitle.text =
                    ResourceUtils.getString(R.string.something_went_wrong_try_again)
            }
            TYPE_NO_LOCATION -> {
                binding.ncvImage.setImageResource(R.drawable.emp_location_not_found)
                binding.ncvTitle.text = ResourceUtils.getString(R.string.location_not_found)
                binding.ncvButton.visibility = View.GONE
            }
            else -> {
                binding.ncvImage.setImageResource(R.drawable.emp_server_error)
                binding.ncvTitle.text =
                    ResourceUtils.getString(R.string.something_went_wrong_try_again)
            }
        }
        //setWidth()
        //ViewUtils.setWidth(mEmptyImageView, imageViewWidth);
    }


    private fun getStuffFromXml(attrs: AttributeSet?) {
        val a = context.theme.obtainStyledAttributes(
            attrs, R.styleable.NoContentView,
            0, 0
        )
        noContentViewData.noContentViewType =
            a.getInt(R.styleable.NoContentView_nocontentview_type, DEFAULT)
        noContentViewData.setDefaultTitleReference(
            a.getResourceId(
                R.styleable.NoContentView_title,
                INVALID_INT
            )
        );
        noContentViewData.setDefaultMessageReference(
            a.getResourceId(
                R.styleable.NoContentView_message,
                INVALID_INT
            )
        );
        //noContentViewData.buttonText =AtomicUiKit.getString(a.getResourceId(R.styleable.NoContentView_buttonText,INVALID_INT))
        noContentViewData.buttonVisiblity =
            a.getBoolean(R.styleable.NoContentView_buttonVisiblity, false)
        a.recycle();
    }

    /**
     * Sets the NoContentViewType [.TYPE_NO_INTERNET], [.TYPE_SOMETHING_WRONG]
     */
    fun setNxoContentViewType(@NoContentViewType type: Int) {
        noContentViewData.noContentViewType = type
        populateNoContentView()
    }


    fun setOnRefreshClickListener(onButtonClickListener: OnButtonClickListener?) {
        if (onButtonClickListener != null) {
            binding.ncvButton.setOnClickListener {
                onButtonClickListener.onClick(it)
            }
        }
    }


    override fun setBackgroundColor(color: Int) {
        super.setBackgroundColor(color)
        // findViewById(R.id.no_content_layout).setBackgroundColor(color);
    }

    override fun setItem(item_T: NoContentViewData) {
        if (item_T == null) return
        noContentViewData = item_T
        populateNoContentView()
    }


    @IntDef(
        DEFAULT,
        TYPE_NO_INTERNET,
        TYPE_SOMETHING_WRONG,
        TYPE_NO_CONTENT,
        TYPE_NO_LOCATION,
    )
    annotation class NoContentViewType
    companion object {
        const val DEFAULT = -1
        const val TYPE_NO_INTERNET = 0
        const val TYPE_SOMETHING_WRONG = 1
        const val TYPE_NO_CONTENT = 2
        const val TYPE_NO_LOCATION = 3

    }
}