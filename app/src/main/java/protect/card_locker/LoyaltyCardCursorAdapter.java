package protect.card_locker;

import android.content.Context;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.SparseBooleanArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.ViewOutlineProvider;
import android.animation.AnimatorInflater;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.core.graphics.BlendModeColorFilterCompat;
import androidx.core.graphics.BlendModeCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.util.ArrayList;

import protect.card_locker.async.TaskHandler;
import protect.card_locker.databinding.LoyaltyCardLayoutBinding;
import protect.card_locker.preferences.Settings;
import protect.card_locker.shared.ForegroundColorHelper;

public class LoyaltyCardCursorAdapter extends BaseCursorAdapter<LoyaltyCardCursorAdapter.LoyaltyCardListItemViewHolder> {
    private int mCurrentSelectedIndex = -1;
    boolean mDarkModeEnabled;
    public final Context mContext;
    private final CardAdapterListener mListener;
    private final LoyaltyCardListDisplayOptionsManager mLoyaltyCardListDisplayOptions;
    protected SparseBooleanArray mSelectedItems;
    protected SparseBooleanArray mAnimationItemsIndex;
    private boolean mReverseAllAnimations = false;
    private long mExpandedId = -1;
    private boolean mStackAllowed = false;
    private final TaskHandler mBarcodeTasks = new TaskHandler();

    public LoyaltyCardCursorAdapter(Context inputContext, Cursor inputCursor, CardAdapterListener inputListener, Runnable inputSwapCursorCallback) {
        super(inputCursor, DBHelper.LoyaltyCardDbIds.ID);
        setHasStableIds(true);
        mContext = inputContext;
        mListener = inputListener;

        Runnable refreshCardsCallback = () -> notifyDataSetChanged();

        mLoyaltyCardListDisplayOptions = new LoyaltyCardListDisplayOptionsManager(mContext, refreshCardsCallback, inputSwapCursorCallback);
        mSelectedItems = new SparseBooleanArray();
        mAnimationItemsIndex = new SparseBooleanArray();

        mDarkModeEnabled = Utils.isDarkModeEnabled(inputContext);

        swapCursor(inputCursor);
    }

    public void showDisplayOptionsDialog() {
        mLoyaltyCardListDisplayOptions.showDisplayOptionsDialog();
    }

    public boolean showingArchivedCards() {
        return mLoyaltyCardListDisplayOptions.showingArchivedCards();
    }

    @NonNull
    @Override
    public LoyaltyCardListItemViewHolder onCreateViewHolder(@NonNull ViewGroup inputParent, int inputViewType) {
        LoyaltyCardLayoutBinding loyaltyCardLayoutBinding = LoyaltyCardLayoutBinding.inflate(
                LayoutInflater.from(inputParent.getContext()),
                inputParent,
                false
        );
        return new LoyaltyCardListItemViewHolder(loyaltyCardLayoutBinding, mListener);
    }

    public void setStackAllowed(boolean allowed) {
        mStackAllowed = allowed;
    }

    public static boolean canExpand(LoyaltyCard card) {
        return card.barcodeType != null && card.cardId != null && !card.cardId.isEmpty();
    }

    public boolean isExpanded(int position) {
        return mExpandedId != -1 && position >= 0 && position < getItemCount() && getItemId(position) == mExpandedId;
    }

    public void setExpandedId(long id) {
        mExpandedId = id;
        notifyDataSetChanged();
    }

    private int errorColor() {
        return MaterialColors.getColor(mContext, androidx.appcompat.R.attr.colorError, Color.RED);
    }

    public LoyaltyCard getCard(int position) {
        mCursor.moveToPosition(position);
        return LoyaltyCard.fromCursor(mContext, mCursor);
    }

    public void onBindViewHolder(LoyaltyCardListItemViewHolder inputHolder, Cursor inputCursor) {
        // Invisible until we want to show something more
        boolean showDivider = false;
        inputHolder.mDivider.setVisibility(View.GONE);

        LoyaltyCard loyaltyCard = LoyaltyCard.fromCursor(mContext, inputCursor);
        Bitmap icon = loyaltyCard.getImageThumbnail(mContext);

        if (mLoyaltyCardListDisplayOptions.showingNameBelowThumbnail() && icon != null) {
            showDivider = true;
            inputHolder.setStoreField(loyaltyCard.store);
        } else {
            inputHolder.setStoreField(null);
        }

        if (mLoyaltyCardListDisplayOptions.showingNote() && !loyaltyCard.note.isEmpty()) {
            showDivider = true;
            inputHolder.setNoteField(loyaltyCard.note);
        } else {
            inputHolder.setNoteField(null);
        }

        if (mLoyaltyCardListDisplayOptions.showingCardId() && !loyaltyCard.cardId.isEmpty()) {
            inputHolder.setExtraField(inputHolder.mCardIdField, loyaltyCard.cardId, null, showDivider);
        } else {
            inputHolder.setExtraField(inputHolder.mCardIdField, null, null, false);
        }

        if (mLoyaltyCardListDisplayOptions.showingBalance() && !loyaltyCard.balance.equals(new BigDecimal("0"))) {
            inputHolder.setExtraField(inputHolder.mBalanceField, Utils.formatBalance(mContext, loyaltyCard.balance, loyaltyCard.balanceType), null, showDivider);
        } else {
            inputHolder.setExtraField(inputHolder.mBalanceField, null, null, false);
        }

        if (mLoyaltyCardListDisplayOptions.showingValidity() && loyaltyCard.validFrom != null) {
            inputHolder.setExtraField(inputHolder.mValidFromField, DateFormat.getDateInstance(DateFormat.MEDIUM).format(loyaltyCard.validFrom), Utils.isNotYetValid(loyaltyCard.validFrom) ? errorColor() : null, showDivider);
        } else {
            inputHolder.setExtraField(inputHolder.mValidFromField, null, null, false);
        }

        if (mLoyaltyCardListDisplayOptions.showingValidity() && loyaltyCard.expiry != null) {
            inputHolder.setExtraField(inputHolder.mExpiryField, DateFormat.getDateInstance(DateFormat.MEDIUM).format(loyaltyCard.expiry), Utils.hasExpired(loyaltyCard.expiry) ? errorColor() : null, showDivider);
        } else {
            inputHolder.setExtraField(inputHolder.mExpiryField, null, null, false);
        }

        Settings settings = new Settings(mContext);
        boolean stack = mStackAllowed && settings.getCardListStack();

        inputHolder.mCardIcon.setContentDescription(loyaltyCard.store);
        inputHolder.applyCardTextStyle(stack);
        int headerColor = Utils.setIconOrTextWithBackground(mContext, loyaltyCard, icon, inputHolder.mCardIcon, inputHolder.mCardText, stack ? 1 : settings.getPreferredColumnCount());
        if (!stack) {
            inputHolder.fitLongestWord(16, 11);
        }

        inputHolder.mExpiredBadge.setVisibility(loyaltyCard.expiry != null && Utils.hasExpired(loyaltyCard.expiry) ? View.VISIBLE : View.GONE);

        if (stack) {
            inputHolder.applyStackStyle(loyaltyCard, icon, headerColor);
        } else {
            inputHolder.applyGridStyle();
        }
        bindBarcode(inputHolder, loyaltyCard, stack && loyaltyCard.id == mExpandedId && canExpand(loyaltyCard));

        inputHolder.toggleCardStateIcon(loyaltyCard.starStatus != 0, loyaltyCard.archiveStatus != 0);
        inputHolder.fitTitleToBadges(stack);
        inputHolder.setMuted(stack && inputHolder.mExpiredBadge.getVisibility() == View.VISIBLE);

        inputHolder.itemView.setActivated(mSelectedItems.get(inputCursor.getPosition(), false));
        applyIconAnimation(inputHolder, inputCursor.getPosition());
        applyClickEvents(inputHolder, inputCursor.getPosition());

        // Force redraw to fix size not shrinking after data change
        inputHolder.mRow.requestLayout();
    }

    private void bindBarcode(LoyaltyCardListItemViewHolder holder, LoyaltyCard card, boolean expanded) {
        if (!expanded) {
            holder.mBarcodeStrip.setVisibility(View.GONE);
            holder.mBarcodeImage.setImageDrawable(null);
            return;
        }
        holder.mOverlayNumber.setVisibility(View.GONE);
        holder.mOverlayBalance.setVisibility(View.GONE);
        boolean square = card.barcodeType.isSquare();
        android.widget.FrameLayout.LayoutParams params = (android.widget.FrameLayout.LayoutParams) holder.mBarcodeStrip.getLayoutParams();
        int side = holder.dp(square ? 120 : 64);
        params.height = side;
        params.width = square ? side : ViewGroup.LayoutParams.MATCH_PARENT;
        params.bottomMargin = holder.dp(square ? 14 : 20);
        int horizontalPadding = holder.dp(square ? 8 : 16);
        holder.mBarcodeStrip.setPaddingRelative(horizontalPadding, holder.dp(8), horizontalPadding, holder.dp(8));
        holder.mBarcodeStrip.setLayoutParams(params);
        holder.mBarcodeStrip.setVisibility(View.VISIBLE);
        holder.mBarcodeFallback.setVisibility(View.GONE);
        holder.mBarcodeImage.setVisibility(View.VISIBLE);
        String value = card.barcodeId != null ? card.barcodeId : card.cardId;
        holder.mBarcodeImage.post(() -> {
            if (holder.mBarcodeImage.getWidth() <= 0 || holder.mBarcodeImage.getHeight() <= 0) {
                return;
            }
            if (!card.barcodeType.isSupported()) {
                holder.mBarcodeImage.setVisibility(View.GONE);
                holder.mBarcodeFallback.setText(card.cardId);
                holder.mBarcodeFallback.setVisibility(View.VISIBLE);
                return;
            }
            mBarcodeTasks.flushTaskList(TaskHandler.TYPE.BARCODE, true, false, false);
            mBarcodeTasks.executeTask(TaskHandler.TYPE.BARCODE, new BarcodeImageWriterTask(
                    mContext.getApplicationContext(), holder.mBarcodeImage, value, card.barcodeType,
                    card.barcodeEncoding, null, false, success -> {
                        if (!success) {
                            holder.mBarcodeImage.setImageDrawable(null);
                            holder.mBarcodeImage.setVisibility(View.GONE);
                            holder.mBarcodeFallback.setText(card.cardId);
                            holder.mBarcodeFallback.setVisibility(View.VISIBLE);
                        }
                    }, false, false));
        });
    }

    private void applyClickEvents(LoyaltyCardListItemViewHolder inputHolder, final int inputPosition) {
        inputHolder.mRow.setOnClickListener(inputView -> mListener.onRowClicked(inputPosition));

        inputHolder.mRow.setOnLongClickListener(inputView -> {
            mListener.onRowLongClicked(inputPosition);
            inputView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            return true;
        });
    }

    private boolean itemSelected(int inputPosition) {
        return mSelectedItems.get(inputPosition, false);
    }

    private void applyIconAnimation(LoyaltyCardListItemViewHolder inputHolder, int inputPosition) {
        if (itemSelected(inputPosition)) {
            inputHolder.mTickIcon.setVisibility(View.VISIBLE);
            if (mCurrentSelectedIndex == inputPosition) {
                resetCurrentIndex();
            }
        } else {
            inputHolder.mTickIcon.setVisibility(View.GONE);
            if ((mReverseAllAnimations && mAnimationItemsIndex.get(inputPosition, false)) || mCurrentSelectedIndex == inputPosition) {
                resetCurrentIndex();
            }
        }
    }

    public void toggleSelection(int inputPosition) {
        mCurrentSelectedIndex = inputPosition;
        if (mSelectedItems.get(inputPosition, false)) {
            mSelectedItems.delete(inputPosition);
            mAnimationItemsIndex.delete(inputPosition);
        } else {
            mSelectedItems.put(inputPosition, true);
            mAnimationItemsIndex.put(inputPosition, true);
        }
        notifyDataSetChanged();
    }

    public void clearSelections() {
        mReverseAllAnimations = true;
        mSelectedItems.clear();
        notifyDataSetChanged();
    }

    public int getSelectedItemCount() {
        return mSelectedItems.size();
    }

    public ArrayList<LoyaltyCard> getSelectedItems() {

        ArrayList<LoyaltyCard> result = new ArrayList<>();

        int i;
        for (i = 0; i < mSelectedItems.size(); i++) {
            mCursor.moveToPosition(mSelectedItems.keyAt(i));
            result.add(LoyaltyCard.fromCursor(mContext, mCursor));
        }

        return result;
    }

    private void resetCurrentIndex() {
        mCurrentSelectedIndex = -1;
    }

    public interface CardAdapterListener {
        void onRowClicked(int inputPosition);

        void onRowLongClicked(int inputPosition);
    }

    public class LoyaltyCardListItemViewHolder extends RecyclerView.ViewHolder {

        public TextView mCardText, mStoreField, mNoteField, mCardIdField, mBalanceField, mValidFromField, mExpiryField;
        public ImageView mCardIcon, mTickIcon;
        public MaterialCardView mRow;
        public android.view.View mStar, mArchived;
        public View mDivider;
        public TextView mOverlayNumber, mOverlayBalance, mExpiredBadge;
        public MaterialCardView mIconLayout;
        public View mBarcodeStrip;
        public ImageView mBarcodeImage;
        public TextView mBarcodeFallback;
        private final android.content.res.ColorStateList mDefaultRowColor;
        private int mTickPeekPx = 0;
        private final float mDefaultRowElevation;

        protected LoyaltyCardListItemViewHolder(LoyaltyCardLayoutBinding loyaltyCardLayoutBinding, CardAdapterListener inputListener) {
            super(loyaltyCardLayoutBinding.getRoot());
            View inputView = loyaltyCardLayoutBinding.getRoot();
            mRow = loyaltyCardLayoutBinding.row;
            mDivider = loyaltyCardLayoutBinding.infoDivider;
            mStoreField = loyaltyCardLayoutBinding.store;
            mNoteField = loyaltyCardLayoutBinding.note;
            mCardIdField = loyaltyCardLayoutBinding.cardId;
            mBalanceField = loyaltyCardLayoutBinding.balance;
            mValidFromField = loyaltyCardLayoutBinding.validFrom;
            mExpiryField = loyaltyCardLayoutBinding.expiry;
            mCardIcon = loyaltyCardLayoutBinding.thumbnail;
            mCardText = loyaltyCardLayoutBinding.thumbnailText;
            mStar = loyaltyCardLayoutBinding.star;
            mArchived = loyaltyCardLayoutBinding.archivedIcon;
            mTickIcon = loyaltyCardLayoutBinding.selectedThumbnail;
            mOverlayNumber = loyaltyCardLayoutBinding.overlayNumber;
            mOverlayBalance = loyaltyCardLayoutBinding.overlayBalance;
            mExpiredBadge = loyaltyCardLayoutBinding.expiredBadge;
            mIconLayout = loyaltyCardLayoutBinding.iconLayout;
            mBarcodeStrip = loyaltyCardLayoutBinding.barcodeStrip;
            mBarcodeImage = loyaltyCardLayoutBinding.barcodeImage;
            mBarcodeFallback = loyaltyCardLayoutBinding.barcodeFallback;
            mTickIcon.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                    v.post(() -> updateTickPadding(v.getHeight())));
            mDefaultRowColor = mRow.getCardBackgroundColor();
            mDefaultRowElevation = mRow.getCardElevation();
            if (new Settings(mContext).getAnimations()) {
                mRow.setStateListAnimator(AnimatorInflater.loadStateListAnimator(mContext, R.animator.card_press));
            }
            inputView.setOnLongClickListener(view -> {
                inputListener.onRowClicked(getAdapterPosition());
                inputView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                return true;
            });
        }

        private void setExtraField(TextView field, String text, Integer color, boolean showDivider) {
            // If text is null, hide the field
            // If iconColor is null, use the default text and icon color based on theme
            if (text == null) {
                field.setVisibility(View.GONE);
                field.requestLayout();
                return;
            }

            // Shown when there is a name and/or note and at least 1 extra field
            if (showDivider) {
                mDivider.setVisibility(View.VISIBLE);
            }

            field.setText(text);
            int mutedColor = MaterialColors.getColor(field, com.google.android.material.R.attr.colorOnSurfaceVariant);
            field.setTextColor(color != null ? color : mutedColor);
            field.setVisibility(View.VISIBLE);

            Drawable icon = field.getCompoundDrawables()[0];
            if (icon == null) {
                icon = field.getCompoundDrawablesRelative()[0];
            }
            if (icon != null) {
                icon.mutate();
                int size = dp(16);
                icon.setBounds(0, 0, size, size);
                field.setCompoundDrawablesRelative(icon, null, null, null);
                icon.setColorFilter(BlendModeColorFilterCompat.createBlendModeColorFilterCompat(color != null ? color : mutedColor, BlendModeCompat.SRC_ATOP));
            }

            field.requestLayout();
        }

        int dp(float value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, mContext.getResources().getDisplayMetrics()));
        }

        public void applyCardTextStyle(boolean stack) {
            if (stack) {
                TextViewCompat.setAutoSizeTextTypeWithDefaults(mCardText, TextViewCompat.AUTO_SIZE_TEXT_TYPE_NONE);
                mCardText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                mCardText.setGravity(Gravity.TOP | Gravity.START);
                mCardText.setPaddingRelative(dp(20), dp(18), dp(64), dp(18));
                mCardText.setEllipsize(android.text.TextUtils.TruncateAt.END);
            } else {
                TextViewCompat.setAutoSizeTextTypeWithDefaults(mCardText, TextViewCompat.AUTO_SIZE_TEXT_TYPE_NONE);
                mCardText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                mCardText.setGravity(Gravity.TOP | Gravity.START);
                mCardText.setPaddingRelative(dp(14), dp(12), dp(36), dp(12));
                mCardText.setEllipsize(android.text.TextUtils.TruncateAt.END);
            }
        }

        private void placeBadges(boolean stack) {
            android.widget.FrameLayout.LayoutParams badgeParams = (android.widget.FrameLayout.LayoutParams) mExpiredBadge.getLayoutParams();
            if (stack) {
                badgeParams.gravity = Gravity.TOP | Gravity.END;
                badgeParams.topMargin = dp(18);
                badgeParams.bottomMargin = 0;
                badgeParams.setMarginStart(0);
                badgeParams.setMarginEnd(dp(64));
            } else {
                badgeParams.gravity = Gravity.BOTTOM | Gravity.START;
                badgeParams.topMargin = 0;
                badgeParams.bottomMargin = dp(10);
                badgeParams.setMarginStart(dp(12));
                badgeParams.setMarginEnd(0);
            }
            mExpiredBadge.setLayoutParams(badgeParams);

            View icons = (View) mStar.getParent();
            android.widget.FrameLayout.LayoutParams iconParams = (android.widget.FrameLayout.LayoutParams) icons.getLayoutParams();
            int margin = stack ? dp(18) : dp(10);
            iconParams.topMargin = margin;
            iconParams.setMarginEnd(margin);
            icons.setLayoutParams(iconParams);
        }

        public void applyStackStyle(LoyaltyCard loyaltyCard, Bitmap icon, int headerColor) {
            placeBadges(true);
            mTickPeekPx = dp(new Settings(mContext).getStackPeekDp());
            updateTickPadding(mTickIcon.getHeight());
            mStoreField.setVisibility(View.GONE);
            mNoteField.setVisibility(View.GONE);
            mDivider.setVisibility(View.GONE);
            mCardIdField.setVisibility(View.GONE);
            mBalanceField.setVisibility(View.GONE);
            mValidFromField.setVisibility(View.GONE);
            mExpiryField.setVisibility(View.GONE);

            mRow.setCardBackgroundColor(Color.TRANSPARENT);
            mRow.setCardElevation(0);
            Settings cardSettings = new Settings(mContext);
            mRow.setRadius(dp(cardSettings.getCardRadiusDp()));
            mIconLayout.setRadius(dp(cardSettings.getCardRadiusDp()));
            mIconLayout.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            mIconLayout.setCardElevation(cardSettings.getCardShadows() ? dp(6) : 0);

            if (icon != null) {
                mOverlayNumber.setVisibility(View.GONE);
                mOverlayBalance.setVisibility(View.GONE);
                return;
            }

            mCardText.setMaxLines(1);
            int foreground = ForegroundColorHelper.Companion.needsDarkForeground(headerColor) ? Color.BLACK : Color.WHITE;

            String cardId = loyaltyCard.cardId == null ? "" : loyaltyCard.cardId;
            if (cardId.isEmpty() || !cardSettings.getShowNumber()) {
                mOverlayNumber.setVisibility(View.GONE);
            } else {
                mOverlayNumber.setText(cardId.length() > 4 ? "\u2022\u2022\u2022\u2022 " + cardId.substring(cardId.length() - 4) : cardId);
                mOverlayNumber.setTextColor(foreground);
                mOverlayNumber.setAlpha(0.85f);
                mOverlayNumber.setVisibility(View.VISIBLE);
            }

            if (cardSettings.getShowBalance() && loyaltyCard.balance != null && loyaltyCard.balance.compareTo(BigDecimal.ZERO) != 0) {
                mOverlayBalance.setText(Utils.formatBalance(mContext, loyaltyCard.balance, loyaltyCard.balanceType));
                mOverlayBalance.setTextColor(foreground);
                mOverlayBalance.setVisibility(View.VISIBLE);
            } else {
                mOverlayBalance.setVisibility(View.GONE);
            }
        }

        public void applyGridStyle() {
            placeBadges(false);
            mTickPeekPx = 0;
            updateTickPadding(mTickIcon.getHeight());
            mCardText.setMaxLines(2);
            mRow.setCardBackgroundColor(mDefaultRowColor);
            Settings cardSettings = new Settings(mContext);
            mRow.setCardElevation(cardSettings.getCardShadows() ? mDefaultRowElevation : 0);
            mRow.setRadius(dp(cardSettings.getCardRadiusDp()));
            mIconLayout.setRadius(dp(Math.max(4, cardSettings.getCardRadiusDp() - 4)));
            mIconLayout.setOutlineProvider(null);
            mIconLayout.setCardElevation(0);
            mOverlayNumber.setVisibility(View.GONE);
            mOverlayBalance.setVisibility(View.GONE);
        }

        public void setStoreField(String text) {
            if (text == null) {
                mStoreField.setVisibility(View.GONE);
            } else {
                mStoreField.setVisibility(View.VISIBLE);
                mStoreField.setText(text);
            }
            mStoreField.requestLayout();
        }

        public void setNoteField(String text) {
            if (text == null) {
                mNoteField.setVisibility(View.GONE);
            } else {
                mNoteField.setVisibility(View.VISIBLE);
                mNoteField.setText(text);
            }
            mNoteField.requestLayout();
        }

        public void fitLongestWord(float maxSp, float minSp) {
            TextView text = mCardText;
            text.post(() -> {
                int available = text.getWidth() - text.getTotalPaddingLeft() - text.getTotalPaddingRight();
                CharSequence value = text.getText();
                if (available <= 0 || value == null || value.length() == 0) {
                    return;
                }
                float spPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 1, mContext.getResources().getDisplayMetrics());
                android.text.TextPaint paint = new android.text.TextPaint(text.getPaint());
                float size = maxSp;
                while (size > minSp && breaksInsideWord(value, paint, size * spPx, available, text.getMaxLines())) {
                    size -= 0.5f;
                }
                if (Math.abs(text.getTextSize() - size * spPx) > 0.5f) {
                    text.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
                }
            });
        }

        private boolean breaksInsideWord(CharSequence value, android.text.TextPaint paint, float sizePx, int width, int maxLines) {
            paint.setTextSize(sizePx);
            android.text.StaticLayout layout = android.text.StaticLayout.Builder.obtain(value, 0, value.length(), paint, width)
                    .setMaxLines(maxLines)
                    .build();
            for (int line = 0; line < layout.getLineCount() - 1; line++) {
                int end = layout.getLineEnd(line);
                if (end > 0 && end < value.length() && !Character.isWhitespace(value.charAt(end - 1)) && !Character.isWhitespace(value.charAt(end))) {
                    return true;
                }
            }
            return false;
        }

        private void updateTickPadding(int height) {
            int bottomPadding = mTickPeekPx > 0 && height > 0 ? Math.max(0, height - mTickPeekPx) : 0;
            if (mTickIcon.getPaddingBottom() != bottomPadding) {
                mTickIcon.setPadding(0, 0, 0, bottomPadding);
            }
        }

        public void fitTitleToBadges(boolean stack) {
            int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
            View icons = (View) mStar.getParent();
            int iconsWidth = 0;
            if (mStar.getVisibility() == View.VISIBLE || mArchived.getVisibility() == View.VISIBLE) {
                icons.measure(unspecified, unspecified);
                iconsWidth = icons.getMeasuredWidth();
            }
            int iconsEnd = stack ? dp(18) : dp(10);
            int titleEnd = iconsWidth > 0 ? iconsEnd + iconsWidth + dp(8) : dp(stack ? 20 : 14);

            if (stack && mExpiredBadge.getVisibility() == View.VISIBLE) {
                int badgeEnd = iconsWidth > 0 ? iconsEnd + iconsWidth + dp(8) : iconsEnd;
                android.widget.FrameLayout.LayoutParams badgeParams = (android.widget.FrameLayout.LayoutParams) mExpiredBadge.getLayoutParams();
                badgeParams.setMarginEnd(badgeEnd);
                mExpiredBadge.setLayoutParams(badgeParams);
                mExpiredBadge.measure(unspecified, unspecified);
                titleEnd = badgeEnd + mExpiredBadge.getMeasuredWidth() + dp(8);
            }

            mCardText.setPaddingRelative(mCardText.getPaddingStart(), mCardText.getPaddingTop(), titleEnd, mCardText.getPaddingBottom());
        }

        public void setMuted(boolean muted) {
            if (muted) {
                android.graphics.ColorMatrix matrix = new android.graphics.ColorMatrix();
                matrix.setSaturation(0.55f);
                android.graphics.Paint paint = new android.graphics.Paint();
                paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(matrix));
                mIconLayout.setLayerType(View.LAYER_TYPE_HARDWARE, paint);
            } else if (mIconLayout.getLayerType() != View.LAYER_TYPE_NONE) {
                mIconLayout.setLayerType(View.LAYER_TYPE_NONE, null);
            }
        }

        public void toggleCardStateIcon(boolean enableStar, boolean enableArchive) {
            if (enableStar) {
                mStar.setVisibility(View.VISIBLE);
            } else{
                mStar.setVisibility(View.GONE);
            }

            if (enableArchive) {
                mArchived.setVisibility(View.VISIBLE);
            } else{
                mArchived.setVisibility(View.GONE);
            }
        }
    }
}
