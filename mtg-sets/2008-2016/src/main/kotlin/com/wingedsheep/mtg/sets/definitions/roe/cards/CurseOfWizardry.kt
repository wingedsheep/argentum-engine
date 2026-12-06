package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Curse of Wizardry
 * {2}{B}{B}
 * Enchantment
 *
 * As this enchantment enters, choose a color.
 * Whenever a player casts a spell of the chosen color, that player loses 1 life.
 *
 * The color is stored at ETB via [EntersWithChoice] (ChoiceType.COLOR), as on Diamond Mare.
 * The trigger watches every player's casts, filtered by the color chosen on this permanent,
 * and the caster ([Player.TriggeringPlayer]) loses the life — including you (ruling).
 */
val CurseOfWizardry = card("Curse of Wizardry") {
    manaCost = "{2}{B}{B}"
    typeLine = "Enchantment"
    oracleText = "As this enchantment enters, choose a color.\n" +
        "Whenever a player casts a spell of the chosen color, that player loses 1 life."

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.sharingChosenColorWithSource())
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        description = "Whenever a player casts a spell of the chosen color, that player loses 1 life."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Kekai Kotaki"
        flavorText = "\"We must all push through the pain to heal our world.\"\n—Ayli, Kamsa cleric"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/162535ea-87be-4ea7-a006-b63ae981f453.jpg?1783941987"
        ruling("2010-06-15", "Curse of Wizardry affects all players, including you.")
        ruling("2010-06-15", "If a player casts a spell of the chosen color, Curse of Wizardry's second ability triggers and goes on the stack on top of it. The ability will resolve before the spell does.")
    }
}
