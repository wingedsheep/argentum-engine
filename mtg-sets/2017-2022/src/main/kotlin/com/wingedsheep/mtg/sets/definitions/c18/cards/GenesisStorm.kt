package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GenesisStorm = card("Genesis Storm") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "When you cast this spell, copy it for each time you've cast your commander from the command zone " +
        "this game.\n" +
        "Reveal cards from the top of your library until you reveal a nonland permanent card. You may put " +
        "that card onto the battlefield. Then put all cards revealed this way that weren't put onto the " +
        "battlefield on the bottom of your library in a random order."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(
            target = EffectTarget.TriggeringEntity,
            copies = DynamicAmounts.commanderCastCount(),
            mayChooseNewTargets = false,
        )
    }

    spell {
        effect = Effects.Pipeline {
            val (match, revealed) = gatherUntilMatch(GameObjectFilter.NonlandPermanent)
            reveal(revealed)
            val chosen = chooseUpTo(1, match, prompt = "You may put that card onto the battlefield")
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(exclude(revealed, chosen), order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/066578ed-ffaf-473d-87b8-e614035748b6.jpg?1783934335"
        ruling("2018-07-13", "If you choose not to put the nonland permanent card you reveal onto the battlefield, you’ll put it on the bottom of your library with the other cards.")
        ruling("2018-07-13", "Each Storm’s triggered ability can copy the Storm spell even if that spell is countered before that ability resolves.")
        ruling("2018-07-13", "If your commander was countered, that time you cast it still counts.")
        ruling("2018-07-13", "Each copy resolves one at a time. Any abilities that trigger on the permanent entering the battlefield resolve before the next copy resolves. The original spell is the last to resolve.")
        ruling("2018-07-13", "If your library no longer has any nonland permanent cards, you’ll reveal your library and then put it back in a random order.")
        ruling("2018-07-13", "The copies are created on the stack, so they’re not “cast.” Abilities that trigger when a player casts a spell (such as the Storm’s ability itself) won’t trigger.")
        ruling("2018-07-13", "Each Storm’s triggered ability counts only how many times you’ve cast your commander from the command zone before that triggered ability resolves. If you cast your commander again later, you won’t get another copy.")
        ruling("2018-10-05", "If you have multiple commanders, you’ll copy this spell for each time you’ve cast either of them. For example, if you’ve cast one commander once and one twice, you’ll copy this spell three times.")
    }
}
