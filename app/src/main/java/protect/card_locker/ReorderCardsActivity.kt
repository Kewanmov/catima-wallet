package protect.card_locker

import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.edit
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import protect.card_locker.databinding.ReorderCardsActivityBinding
import protect.card_locker.shared.ForegroundColorHelper
import java.util.Collections

class ReorderCardsActivity : CatimaAppCompatActivity() {

    private lateinit var binding: ReorderCardsActivityBinding
    private lateinit var database: SQLiteDatabase
    private val cards = mutableListOf<LoyaltyCard>()
    private lateinit var adapter: ReorderAdapter
    private lateinit var touchHelper: ItemTouchHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ReorderCardsActivityBinding.inflate(layoutInflater)
        setTitle(R.string.reorder_cards)
        setContentView(binding.root)
        Utils.applyWindowInsets(binding.root)
        setSupportActionBar(binding.toolbar)
        enableToolbarBackButton()
        binding.toolbar.isTitleCentered = true

        database = DBHelper(this).writableDatabase
        loadCards()

        adapter = ReorderAdapter()
        binding.reorderList.layoutManager = LinearLayoutManager(this)
        binding.reorderList.adapter = adapter

        touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false
                Collections.swap(cards, from, to)
                adapter.notifyItemMoved(from, to)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun isLongPressDragEnabled(): Boolean = true

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                saveOrder()
                adapter.notifyItemRangeChanged(0, cards.size)
            }
        })
        touchHelper.attachToRecyclerView(binding.reorderList)

        binding.reorderEmpty.visibility = if (cards.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadCards() {
        cards.clear()
        val cursor = DBHelper.getLoyaltyCardCursor(
            database, "", null,
            DBHelper.LoyaltyCardOrder.Custom, DBHelper.LoyaltyCardOrderDirection.Ascending,
            DBHelper.LoyaltyCardArchiveFilter.Unarchived
        )
        cursor.use {
            while (it.moveToNext()) {
                cards.add(LoyaltyCard.fromCursor(this, it))
            }
        }
    }

    private fun move(position: Int, delta: Int) {
        val target = position + delta
        if (position !in cards.indices || target !in cards.indices) return
        Collections.swap(cards, position, target)
        adapter.notifyItemMoved(position, target)
        adapter.notifyItemRangeChanged(minOf(position, target), 2)
        saveOrder()
        binding.reorderList.scrollToPosition(target)
    }

    private fun saveOrder() {
        val ids = cards.map { it.id }.toMutableList()
        val archivedCursor = DBHelper.getLoyaltyCardCursor(
            database, "", null,
            DBHelper.LoyaltyCardOrder.Custom, DBHelper.LoyaltyCardOrderDirection.Ascending,
            DBHelper.LoyaltyCardArchiveFilter.Archived
        )
        archivedCursor.use {
            while (it.moveToNext()) {
                ids.add(LoyaltyCard.fromCursor(this, it).id)
            }
        }
        DBHelper.setLoyaltyCardPositions(database, this, ids)
        getSharedPreferences(getString(R.string.sharedpreference_sort), MODE_PRIVATE).edit {
            putString(getString(R.string.sharedpreference_sort_order), DBHelper.LoyaltyCardOrder.Custom.name)
            putString(getString(R.string.sharedpreference_sort_direction), DBHelper.LoyaltyCardOrderDirection.Ascending.name)
        }
        ListWidget().updateAll(this)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroy() {
        if (this::database.isInitialized && database.isOpen) {
            database.close()
        }
        super.onDestroy()
    }

    private inner class ReorderHolder(view: View) : RecyclerView.ViewHolder(view) {
        val swatch: TextView = view.findViewById(R.id.reorder_swatch)
        val name: TextView = view.findViewById(R.id.reorder_name)
        val handle: ImageView = view.findViewById(R.id.reorder_handle)
        val up: ImageButton = view.findViewById(R.id.reorder_up)
        val down: ImageButton = view.findViewById(R.id.reorder_down)
    }

    private inner class ReorderAdapter : RecyclerView.Adapter<ReorderHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReorderHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.reorder_card_item, parent, false)
            val holder = ReorderHolder(view)
            holder.handle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    touchHelper.startDrag(holder)
                }
                false
            }
            holder.up.setOnClickListener { move(holder.bindingAdapterPosition, -1) }
            holder.down.setOnClickListener { move(holder.bindingAdapterPosition, 1) }
            return holder
        }

        override fun getItemCount(): Int = cards.size

        override fun onBindViewHolder(holder: ReorderHolder, position: Int) {
            val card = cards[position]
            val color = Utils.getHeaderColor(this@ReorderCardsActivity, card)
            holder.swatch.background.mutate().setTint(color)
            holder.swatch.text = card.store.trim().take(1).uppercase()
            holder.swatch.setTextColor(if (ForegroundColorHelper.needsDarkForeground(color)) Color.BLACK else Color.WHITE)
            holder.name.text = card.store
            holder.up.isEnabled = position > 0
            holder.up.alpha = if (position > 0) 1f else 0.3f
            holder.down.isEnabled = position < cards.size - 1
            holder.down.alpha = if (position < cards.size - 1) 1f else 0.3f
            holder.up.contentDescription = getString(R.string.reorder_move_up, card.store)
            holder.down.contentDescription = getString(R.string.reorder_move_down, card.store)
        }
    }
}
