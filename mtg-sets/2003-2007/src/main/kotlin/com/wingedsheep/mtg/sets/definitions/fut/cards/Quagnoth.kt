package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Quagnoth
 * {5}{G}
 * Creature — Beast
 * 4/5
 *
 * Split second
 * Shroud
 * When a spell or ability an opponent controls causes you to discard this card, return it to your
 * hand.
 *
 * - The discard clause is Psychic Purge's self-bound discard trigger narrowed to an opponent's
 *   spell or ability ([ZoneChangeCause.DiscardedByOpponentEffect]): your own discard spells, discard
 *   costs and the cleanup-step hand-size discard never fire it.
 * - "Return it to your hand" is plain [Effects.ReturnToHand] on [EffectTarget.Self], deliberately
 *   *without* the graveyard guard of `ReturnToHandFromGraveyard`: the trigger fires wherever the
 *   discard sends the card, and the 2007-05-01 ruling returns it from exile when a replacement
 *   (Leyline of the Void) sends it there instead. The trigger's source is bound to the object the
 *   discard made (CR 400.7), so if the card leaves that zone before the ability resolves the
 *   reference is lost and the ability does nothing — the other 2007-05-01 ruling.
 */
val Quagnoth = card("Quagnoth") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 5
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "When a spell or ability an opponent controls causes you to discard this card, return it to your hand."

    keywords(Keyword.SPLIT_SECOND, Keyword.SHROUD)

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        effect = Effects.ReturnToHand(EffectTarget.Self)
        description = "When a spell or ability an opponent controls causes you to discard this card, " +
            "return it to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "150"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/335c3aa3-af89-44ce-955a-69e12d83175f.jpg?1783943094"
        ruling(
            "2007-05-01",
            "If an effect of a spell or ability an opponent controls causes Quagnoth to be discarded, but " +
                "Quagnoth moves from your hand directly to the Exile zone (due to Leyline of the Void, for " +
                "example), the ability will trigger from that zone. It will return Quagnoth to your hand " +
                "from that zone when it resolves."
        )
        ruling(
            "2007-05-01",
            "If an effect of a spell or ability an opponent controls causes Quagnoth to be discarded, but " +
                "Quagnoth leaves its new zone after its ability triggers, the ability will have no effect " +
                "when it resolves."
        )
        ruling(
            "2007-05-01",
            "If Quagnoth is discarded normally (it moves from your hand to your graveyard), its last " +
                "ability triggers from your graveyard. If Yixlid Jailer is on the battlefield, it won't trigger."
        )
    }
}
