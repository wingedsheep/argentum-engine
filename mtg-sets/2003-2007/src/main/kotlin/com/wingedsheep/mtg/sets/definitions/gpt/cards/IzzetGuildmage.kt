package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IzzetGuildmage = card("Izzet Guildmage") {
    manaCost = "{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "({U/R} can be paid with either {U} or {R}.)\n" +
        "{2}{U}: Copy target instant spell you control with mana value 2 or less. You may choose new targets for the copy.\n" +
        "{2}{R}: Copy target sorcery spell you control with mana value 2 or less. You may choose new targets for the copy."

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val spell = target(TargetFilter.InstantSpellOnStack.youControl().manaValueAtMost(2))
        effect = Effects.CopyTargetSpell(spell)
        description = "{2}{U}: Copy target instant spell you control with mana value 2 or less. " +
            "You may choose new targets for the copy."
    }

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val spell = target(TargetFilter.SorcerySpellOnStack.youControl().manaValueAtMost(2))
        effect = Effects.CopyTargetSpell(spell)
        description = "{2}{R}: Copy target sorcery spell you control with mana value 2 or less. " +
            "You may choose new targets for the copy."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecce6ade-8741-4567-8ed3-3e03becc6f1b.jpg"
        ruling("2024-01-12", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2024-01-12", "Any choices made as a spell resolves won't have been made yet once it's copied. Any such choices will be made separately as the copy resolves.")
        ruling("2024-01-12", "If a spell has {X} in its mana cost, include the value chosen for that X when determining the mana value of that spell.")
        ruling("2024-01-12", "The copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
        ruling("2024-01-12", "The controller of a copy can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
        ruling("2024-01-12", "Izzet Guildmage's abilities can copy any instant or sorcery spell with an appropriate mana value, not just one with targets.")
        ruling("2024-01-12", "If you copy a spell, you control the copy. It will resolve before the original spell does.")
        ruling("2024-01-12", "If the spell has damage divided as it was cast, the division can't be changed (although the targets receiving that damage still can). The same is true of spells that distribute counters.")
        ruling("2024-01-12", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
    }
}
