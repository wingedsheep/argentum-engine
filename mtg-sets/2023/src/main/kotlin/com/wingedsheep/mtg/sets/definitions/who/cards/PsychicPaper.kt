package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.SetName
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val PsychicPaper = card("Psychic Paper") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "As this Equipment becomes attached to a creature, choose a creature card name and a creature type.\n" +
        "Equipped creature has ward {1}, it can't be blocked, and its name and creature type are the last " +
        "chosen name and creature type.\n" +
        "Equip {2}"

    replacementEffect(OnEnterRun(
        appliesTo = EventPattern.BecomesAttachedEvent(),
        effect = Effects.Pipeline {
            chooseCardName(pool = CardNamePool.CREATURE, recordOnSource = true)
            chooseOption(OptionType.CREATURE_TYPE, recordOnSource = true)
        }
    ))

    staticAbility {
        ability = GrantWard(WardCost.Mana("{1}"), GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBeBlocked(GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = SetName(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantChosenSubtype(GroupFilter.attachedCreature(), replacesCreatureTypes = true)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "181"
        artist = "Colin Boyer"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eae12c61-0125-4810-b0e4-139c27b1b08b.jpg?1783914614"
        ruling("2023-10-13", "You must choose an existing creature type, such as Time Lord, Vampire, or Warrior. Card types (such as artifact) and supertypes (such as legendary) can't be chosen.")
    }
}
