package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoundDetermined = card("Bound // Determined") {
    colorIdentity = "BGU"
    layout = CardLayout.SPLIT

    face("Bound") {
        manaCost = "{3}{B}{G}"
        typeLine = "Instant"
        oracleText = "Sacrifice a creature. Return up to X cards from your graveyard to your hand, where X is the number of colors that creature was. Exile this card."

        spell {
            effect = Effects.Pipeline {
                val creature = chooseExactly(1, gather(CardSource.ControlledPermanents(filter = GameObjectFilter.Creature, forSacrifice = true)),
                    prompt = "Choose a creature to sacrifice", useTargetingUI = true)
                ifNotEmpty(creature) {
                    val colors = storeNumber(DynamicAmounts.colorCountOf(creature.asTarget))
                    sacrifice(creature)
                    val cards = chooseUpTo(colors.amount, gather(Zone.GRAVEYARD), prompt = "Choose cards to return")
                    toHand(cards)
                }
                run(Effects.Exile(EffectTarget.Self))
            }
        }
    }

    face("Determined") {
        manaCost = "{G}{U}"
        typeLine = "Instant"
        oracleText = "Other spells you control can't be countered this turn.\nDraw a card."

        spell {
            effect = Effects.GrantSpellsCantBeCountered(spellFilter = GameObjectFilter.Any) then
                Effects.DrawCards(1)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9dc20e14-e304-4c14-a87b-322a76e214d5.jpg?1783943387"
        ruling("2006-05-01", "Spells you control may be countered by spells or abilities while Determined is on the stack, waiting to resolve.")
        ruling("2006-05-01", "The cards in the graveyard that you return as part of Bound's effect aren't targeted. They're chosen when the spell resolves. The creature you sacrificed may be one of them.")
        ruling("2006-05-01", "After Determined resolves, any spells or abilities that would counter a spell you control that turn will still resolve. They just won't counter that spell.")
        ruling("2006-05-01", "The creature is sacrificed when Bound resolves. It's not an additional cost. It's not optional. If you can't sacrifice a creature or a colorless creature is sacrificed, no cards are returned.")
        ruling("2022-12-08", "Split cards have two card faces on a single card. The characteristics of the half you didn't cast are ignored while the spell is on the stack.")
        ruling("2022-12-08", "If you copy a spell that's half of a split card, the copy copies that same half. For example, if you copy Assault, the copy is also Assault, not Battery.")
        ruling("2022-12-08", "If an effect allows you to cast a spell with certain characteristics, consider only the characteristics of the half you're casting. For example, if an effect allows you to cast a sorcery spell with mana value 2 or less from among cards in your graveyard, you could cast Assault this way, but not Battery.")
        ruling("2022-12-08", "To cast a split card, choose one of its halves to cast. There's no way to cast both halves of this split card.")
        ruling("2022-12-08", "A split card's characteristics are a combination of its two halves while it is not on the stack. For example, Assault // Battery has a mana value of 5 while it is in your library. If an effect allows you to search your library for a card with mana value 4 or less, you can't find Assault // Battery.")
        ruling("2022-12-08", "Each split card has two names. If an effect instructs you to choose a card name, you may choose one of those names, but not both.")
        ruling("2022-12-08", "Each split card is a single card. For example, if you discard a split card, you've discarded one card, not two. If an effect counts the number of sorcery cards in your graveyard, Assault // Battery counts once, not twice.")
    }
}
