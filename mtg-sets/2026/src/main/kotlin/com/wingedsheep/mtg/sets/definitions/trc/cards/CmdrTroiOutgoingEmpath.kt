package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val CmdrTroiOutgoingEmpath = card("Cmdr. Troi, Outgoing Empath") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Betazoid Human Advisor"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "{T}: Target opponent whose turn it is may cast a spell from their hand without paying its mana " +
        "cost. If they do, you copy that spell. You may choose new targets for the copy. If they don't, " +
        "you draw a card."

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Tap
        target(TargetOpponent(restriction = Conditions.IsPlayersTurn(Player.Candidate)))
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.TargetOpponent)
            val spell = chooseSpell(hand, chooser = Chooser.TargetPlayer)
            val cast = runStoringCollection { key ->
                Effects.CastFromCollectionWithoutPayingCost(spell, caster = Chooser.TargetPlayer, storeCastTo = key)
            }
            ifNotEmpty(cast) {
                run(Effects.CopyTargetSpell(cast.asTarget))
            } orElse {
                run(Effects.DrawCards(1))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "Justyna Dura"
        flavorText = "\"I've discovered it's in joy that the uniqueness of each individual is revealed.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7cc079c8-9c00-439f-9e5d-08e7c8e2c5ed.jpg?1793111777"
        ruling("2026-10-07", "If a player casts a spell with {X} in its mana cost this way, they must choose 0 as the value of X when casting it without paying its mana cost. The copy you create on the stack will inherit the value of X from the original spell, so the value of X will be 0 for the copy as well.")
        ruling("2026-10-07", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new target, then it remains unchanged (even if the current target is illegal).")
        ruling("2026-10-07", "You can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though the same costs were paid for the copy too.")
        ruling("2026-10-07", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2026-10-07", "The target player casts the spell while Cmdr. Troi's activated ability is resolving and still on the stack. Timing restrictions based on its types are ignored.")
        ruling("2026-10-07", "A player who casts a spell \"without paying its mana cost\" can't pay any alternative costs. They can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, they must pay those.")
        ruling("2026-10-07", "The copy you create is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2026-10-07", "A resolving copy of a permanent spell becomes a token. That token isn't \"created\" and won't interact with abilities that care about tokens being created.")
        ruling("2026-10-07", "If you copy a modal spell this way (that is, it says \"Choose one —\" or the like), the copy will have the same mode. A different mode can't be chosen. Notably, you didn't choose a mode for the copy and this doesn't count as facing a dilemma.")
        ruling("2026-10-07", "The copy you create resolves before the spell the target opponent cast. It resolves even if the original spell is countered or otherwise leaves the stack without resolving.")
    }
}
