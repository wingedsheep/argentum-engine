package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceGameLossWith
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheGoldenThrone = card("The Golden Throne") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "Arcane Life-support — If you would lose the game, instead exile The Golden Throne and your life " +
        "total becomes 1.\n" +
        "A Thousand Souls Die Every Day — {T}, Sacrifice a creature: Add three mana in any combination of " +
        "colors."

    replacementEffect(ReplaceGameLossWith(Effects.Exile(EffectTarget.Self) then Effects.SetLifeTotal(1)))

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.AddManaInAnyCombination(3)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9110c5b-bfe5-4164-ba26-7a7f01dabf4d.jpg?1783920819"
        ruling("2022-10-07", "If a spell or ability both destroys The Golden Throne and deals enough damage to you to reduce your life total to zero or less, you will still lose the game. This is because the state-based action that causes a player to lose the game due to having zero or less life won't be performed until after the spell or ability finishes resolving. At that point, The Golden Throne is no longer on the battlefield to apply its replacement effect.")
        ruling("2022-10-07", "In a Two-Headed Giant game, The Golden Throne's ability set's the team's life total to 1, but only you gain or lose life.")
        ruling("2022-10-07", "If an effect says that you can't lose the game, The Golden Throne's first ability doesn't apply.")
        ruling("2022-10-07", "If an effect states that an opponent wins the game, The Golden Throne's effect doesn't apply.")
        ruling("2022-10-07", "For your life total to become 1, you will gain or lose the appropriate amount of life. For example, if your life total is -4 when The Golden Throne's ability applies, it will cause you to gain 5 life. Alternatively, if your life total is 20 when it applies (perhaps because you tried to draw a card from an empty library), you will lose 19 life. Other cards that interact with life gain or life loss will interact with this effect accordingly. Notably, this means that if you can't gain life or the life gain event is modified by another replacement effect, you might still have 0 or less life and still lose the game.")
        ruling("2022-10-07", "The Golden Throne's effect applies any time you would lose the game while it is on the battlefield, even if you're not losing due to your life total being 0 or less. If you would have lost the game because you tried to draw from an empty library, your life total becomes 1 and you won't lose again until you try to draw again and still can't do so. If you would have lost the game due to having ten or more poison counters, your life total becomes 1, but you will lose the game immediately afterward because you still have ten or more poison counters.")
        ruling("2022-10-07", "The Golden Throne's effect does nothing if you concede the game. A player who concedes leaves the game.")
    }
}
