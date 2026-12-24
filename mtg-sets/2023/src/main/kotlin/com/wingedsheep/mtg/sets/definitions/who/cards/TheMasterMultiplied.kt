package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val TheMasterMultiplied = card("The Master, Multiplied") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Time Lord Rogue"
    power = 4
    toughness = 3
    oracleText = "Myriad\n" +
        "The \"legend rule\" doesn't apply to creature tokens you control.\n" +
        "Triggered abilities you control can't cause you to sacrifice or exile creature tokens you control."

    keywords(Keyword.MYRIAD)

    staticAbility {
        ability = LegendRuleDoesNotApplyTo(GameObjectFilter.Creature.youControl().token())
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.CANT_BE_SACRIFICED_BY_OWN_TRIGGERS.name, GroupFilter(GameObjectFilter.Creature.youControl().token()))
    }

    staticAbility {
        ability = GrantKeyword(AbilityFlag.CANT_BE_EXILED_BY_OWN_TRIGGERS.name, GroupFilter(GameObjectFilter.Creature.youControl().token()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Lie Setiawan"
        flavorText = "\"Breaking news! I'm everyone. And everyone in the world is me!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f734ca0-91bc-4496-9bd7-2d09415e850f.jpg?1783914628"
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "Each token copies exactly what was printed on the original creature and nothing else. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2023-10-13", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2023-10-13", "The token creatures all enter the battlefield at the same time.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking at the time it became an attacking creature this combat, or the controller of the planeswalker or the protector of the battle the creature was attacking at the time it became an attacking creature this combat.")
        ruling("2023-10-13", "Notably, the part of myriad that makes you exile the creature tokens at end of combat is a triggered ability. This means that the ability will trigger, but you won't exile the tokens when it resolves. Since the tokens also have myriad, attacking with each of them will cause that myriad ability to trigger, causing the Master to, well . . . multiply.")
        ruling("2023-10-13", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2023-10-13", "You choose whether each token is attacking the player or a planeswalker they control as the token is created.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2024-04-12", "If, while you control The Master, Multiplied, you also control a token legendary permanent and a single nontoken legendary permanent with the same name, the legend rule will not cause you to put either one into your graveyard.")
    }
}
