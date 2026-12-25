package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KrarkTheThumbless = card("Krark, the Thumbless") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Goblin Wizard"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast an instant or sorcery spell, flip a coin. If you lose the flip, return that " +
        "spell to its owner's hand. If you win the flip, copy that spell, and you may choose new targets " +
        "for the copy.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.FlipCoin(
            wonEffect = Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity),
            lostEffect = Effects.ReturnSpellOrPermanentToOwnersHand(EffectTarget.TriggeringEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "189"
        artist = "Mathias Kollros"
        flavorText = "\"Double or nothing.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06a981cd-1951-438e-95c9-68294795638e.jpg?1783928810"
        ruling("2020-11-10", "If you cast a copy of an instant or sorcery card (for example, one created by Mnemonic Deluge), and the spell is returned to its owner's hand, it will cease to exist. You won't be able to cast it again.")
        ruling("2020-11-10", "Krark's ability triggers at the same time as any other abilities that say \"When you cast this spell\" or similar, including cascade. Those abilities may be put on the stack in any order. Those triggered abilities are unaffected by the original spell being returned to hand, countered, or otherwise removed from the stack.")
        ruling("2020-11-10", "The copy from winning the flip is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2020-11-10", "If the spell that's copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2020-11-10", "If you lose the flip, but the spell that caused Krark's triggered ability to trigger isn't on the stack anymore (most likely because it was countered), nothing is returned to your hand. The card stays in its current zone.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "If you win the flip, the spell will be copied even if it doesn't require targets.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "If the spell that's copied is modal (that is, it has a bulleted list of modes), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "If you win the flip, but the spell that caused Krark's triggered ability to trigger isn't on the stack anymore (most likely because it was countered), the copy is still created.")
        ruling("2020-11-10", "You can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
        ruling("2020-11-10", "If you lose the flip and the spell is returned to its owner's hand, it's removed from the stack and won't resolve. This isn't the same as countering the spell, and a spell that can't be countered can be returned to hand.")
        ruling("2020-11-10", "If you win the flip, the copy will resolve before the original spell does.")
        ruling("2020-11-10", "If the spell has damage divided as it was cast (like Monstrous Onslaught), the division can't be changed, although the targets receiving that damage still can. The same is true of spells that distribute counters.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "If you copy a spell with targets, the copy will have the same targets unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for any of the targets, you can't choose a new legal target, that target remains unchanged (even if the current target is illegal).")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}
