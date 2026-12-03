package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CollectionFilter
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Knowledge Pool — Mirrodin Besieged #111
 * {6} · Artifact · Rare
 *
 * Imprint — When this artifact enters, each player exiles the top three cards of their library.
 * Whenever a player casts a spell from their hand, that player exiles it. If the player does,
 * they may cast a spell from among other cards exiled with this artifact without paying its mana
 * cost.
 *
 * Every card goes into Knowledge Pool's linked-exile pile (`linkToSource = true`), so the pile is
 * shared by all players and a player may cast a card an opponent owns. The cast trigger runs under
 * `ForEachPlayer(Player.TriggeringPlayer)` (the Possibility Storm shape), so the choice and the
 * free cast belong to the player who cast the original spell, not to Knowledge Pool's controller:
 *   1. [Effects.ExileTriggeringSpell] exiles the spell from the stack (not a counter) into the
 *      pile — a no-op if it already left the stack (countered, or another Knowledge Pool got it).
 *   2. "If the player does" — the spell must now be in exile *with this* Knowledge Pool; otherwise
 *      nothing else happens.
 *   3. The rest of the pile minus that spell, narrowed to nonland cards ("a spell"), is offered as
 *      an up-to-one choice, and the pick is cast without paying its mana cost during resolution.
 */
val KnowledgePool = card("Knowledge Pool") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Imprint — When this artifact enters, each player exiles the top three cards of " +
        "their library.\nWhenever a player casts a spell from their hand, that player exiles it. " +
        "If the player does, they may cast a spell from among other cards exiled with this " +
        "artifact without paying its mana cost."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.Pipeline {
                val top = gather(CardSource.TopOfLibrary(3, Player.You))
                exile(top, linkToSource = true)
            }
        )
        description = "Imprint — When this artifact enters, each player exiles the top three cards " +
            "of their library."
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND)))
        effect = Effects.ForEachPlayer(
            Player.TriggeringPlayer,
            Effects.Pipeline {
                run(Effects.ExileTriggeringSpell(linkToSource = true))
                val original = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
                ifNotEmpty(
                    original,
                    filter = GameObjectFilter.Any.exiledWithSource().currentlyIn(Zone.EXILE)
                ) {
                    val pool = gather(CardSource.FromLinkedExile())
                    val others = filter(pool, CollectionFilter.ExcludeEntity(EffectTarget.TriggeringEntity))
                    val pick = chooseUpTo(
                        1,
                        from = others,
                        filter = GameObjectFilter.Nonland,
                        showAllCards = true,
                        prompt = "You may cast a spell from among the other cards exiled with " +
                            "Knowledge Pool without paying its mana cost",
                        selectedLabel = "Cast for free"
                    )
                    run(Effects.CastFromCollectionWithoutPayingCost(pick))
                }
            }
        )
        description = "Whenever a player casts a spell from their hand, that player exiles it. If " +
            "the player does, they may cast a spell from among other cards exiled with this " +
            "artifact without paying its mana cost."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Mike Bierek"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/393454c2-b256-4a6e-9bc2-56a47cab5073.jpg?1783941368"
        ruling("2011-06-01", "You may cast any other card exiled by Knowledge Pool, including one owned by an opponent. Any card exiled by Knowledge Pool's \"enters\" ability or its other triggered ability may be cast.")
        ruling("2011-06-01", "The spell a player casts from their hand won't resolve if it's exiled, even if that spell can't be countered by spells or abilities.")
        ruling("2011-06-01", "If the original spell isn't exiled (perhaps because it's countered by another spell or ability before Knowledge Pool's second triggered ability resolves), the rest of the ability does nothing. The player doesn't get to cast an exiled card.")
        ruling("2011-06-01", "If there are no nonland cards exiled by Knowledge Pool, the original spell is still exiled.")
        ruling("2011-06-01", "Timing restrictions based on the card's type are ignored. For example, you can cast an exiled creature card this way. Other restrictions, such as Spinal Embrace's \"Cast Spinal Embrace only during combat\" are not ignored.")
        ruling("2011-06-01", "If the card you cast without paying its mana cost has an X in its mana cost, you must choose 0 as its value.")
        ruling("2011-06-01", "If multiple Knowledge Pools are on the battlefield, keep track of which cards are exiled by each of them. The first triggered ability to resolve will exile the original spell, then the player who cast that spell may cast one of the nonland cards exiled by the Knowledge Pool that generated that triggered ability. The abilities of other Knowledge Pools will do nothing when they resolve, as the original spell will already have been exiled.")
    }
}
