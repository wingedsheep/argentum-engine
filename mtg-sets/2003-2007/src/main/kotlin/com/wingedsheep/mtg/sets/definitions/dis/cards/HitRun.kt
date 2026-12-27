package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val HitRun = card("Hit // Run") {
    colorIdentity = "BGR"
    layout = CardLayout.SPLIT

    face("Hit") {
        manaCost = "{1}{B}{R}"
        typeLine = "Instant"
        oracleText = "Target player sacrifices an artifact or creature of their choice. Hit deals damage to that player equal to that permanent's mana value."

        spell {
            val t = target(Targets.Player)
            effect = Effects.Pipeline {
                val options = gather(CardSource.ControlledPermanents(t.asPlayer, GameObjectFilter.CreatureOrArtifact, forSacrifice = true))
                val permanent = chooseExactly(1, options, chooser = Chooser.TargetPlayer,
                    prompt = "Choose an artifact or creature to sacrifice", useTargetingUI = true)
                ifNotEmpty(permanent) {
                    val value = storeNumber(DynamicAmounts.manaValueOf(permanent.asTarget))
                    sacrifice(permanent)
                    ifNotEmpty(permanent) { run(Effects.DealDamage(value.amount, t)) }
                }
            }
        }
    }

    face("Run") {
        manaCost = "{3}{R}{G}"
        typeLine = "Instant"
        oracleText = "Attacking creatures you control get +1/+0 until end of turn for each other attacking creature."

        spell {
            val attackers = GameObjectFilter.Creature.attacking()
            effect = Patterns.Group.modifyStatsForAll(
                DynamicAmounts.nonNegative(DynamicAmounts.battlefield(Player.Each, attackers).count() - 1),
                DynamicAmounts.fixed(0),
                GroupFilter(attackers.youControl())
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/b/4/b44c30a9-1af4-4287-a809-d2de4e8b4070.jpg?1783943385"
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
    }
}
