package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Imperial Mask
 * {4}{W}
 * Enchantment
 *
 * When this enchantment enters, if it's not a token, each of your teammates creates a token that's
 * a copy of this enchantment.
 * You have hexproof.
 *
 * The per-player loop rebinds "you" to the teammate it visits, so each teammate creates — and owns
 * and controls — their own copy; the caster keeps just the original. Each copy carries the enters
 * trigger too, and "if it's not a token" is what stops it from going off again. Outside team play
 * there are no teammates and the trigger resolves without doing anything.
 */
val ImperialMask = card("Imperial Mask") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, if it's not a token, each of your teammates creates a " +
        "token that's a copy of this enchantment.\n" +
        "You have hexproof. (You can't be the target of spells or abilities your opponents control.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.nontoken())
        effect = Effects.ForEachPlayer(Player.EachTeammate, Effects.CreateTokenCopyOfSelf())
        description = "When this enchantment enters, if it's not a token, each of your teammates " +
            "creates a token that's a copy of this enchantment."
    }

    staticAbility {
        ability = GrantHexproofToController
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb02f692-80a9-4740-afde-cb4792d24774.jpg?1783943124"
    }
}
